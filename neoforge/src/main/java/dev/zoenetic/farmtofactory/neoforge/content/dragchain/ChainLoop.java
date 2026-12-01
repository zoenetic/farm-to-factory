package dev.zoenetic.farmtofactory.neoforge.content.dragchain;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

final class ChainLoop {
    
    private static final double HALF_PI = Math.PI / 2.0;
    
    record Piece(int owner, double start, double length, double originH, double originY, double angle, double radius) {
        
        double h(double along) {
            return radius == 0.0
                ? originH + along * Math.cos(angle)
                : originH + radius * Math.cos(angle + along / radius);
        }
        
        double y(double along) {
            return radius == 0.0
                ? originY + along * Math.sin(angle)
                : originY + radius * Math.sin(angle + along / radius);
        }
        
        double elevation(double along) {
            return radius == 0.0 ? angle : angle + along / radius + HALF_PI;
        }
    }
    
    record Contact(int owner, double at, double angle) {
    }
    
    private final List<Piece> pieces = new ArrayList<>();
    private final List<Contact> contacts = new ArrayList<>();
    private final double radius;
    private final double[] centreH;
    private final double[] centreY;
    private double total;
    private double pitch;
    private final double[] bottomFrom;
    private final double[] bottomTo;
    private boolean onBottom;
    
    private ChainLoop(double radius, double[] centreH, double[] centreY) {
        this.radius = radius;
        this.centreH = centreH;
        this.centreY = centreY;
        this.bottomFrom = new double[centreH.length];
        this.bottomTo = new double[centreH.length];
        Arrays.fill(bottomFrom, Double.NaN);
    }
    
    static ChainLoop of(List<BlockPos> route, Direction facing, double radius, double pitch) {
        int count = route.size();
        double[] h = new double[count];
        double[] y = new double[count];
        BlockPos origin = route.getFirst();
        
        for (int i = 0; i < count; i++) {
            BlockPos offset = route.get(i).subtract(origin);
            h[i] = 16.0 * (offset.getX() * facing.getStepX() + offset.getZ() * facing.getStepZ());
            y[i] = 16.0 * offset.getY();
        }
        
        ChainLoop loop = new ChainLoop(radius, h, y);
        
        if (count < 2) {
            return loop;
        }
        
        double[] angle = new double[count - 1];
        double[] length = new double[count - 1];
        
        for (int i = 0; i < count - 1; i++) {
            angle[i] = Math.atan2(y[i + 1] - y[i], h[i + 1] - h[i]);
            length[i] = Math.hypot(h[i + 1] - h[i], y[i + 1] - y[i]);
        }
        
        double[] bend = new double[count];
        
        for (int j = 1; j < count - 1; j++) {
            bend[j] = angle[j] - angle[j - 1];
        }
        
        loop.onBottom = true;
        loop.contact(0, angle[0] - HALF_PI);
        
        for (int i = 0; i < count - 1; i++) {
            double down = angle[i] - HALF_PI;
            double from = i > 0 && bend[i] < 0.0 ? loop.trim(bend[i]) : 0.0;
            double to = length[i] - (i + 1 < count - 1 && bend[i + 1] < 0.0 ? loop.trim(bend[i + 1]) : 0.0);
            
            loop.line(i, h[i], y[i], angle[i], down, from, length[i] / 2.0);
            loop.line(i + 1, h[i], y[i], angle[i], down, length[i] / 2.0, to);
            
            if (i + 1 < count - 1 && bend[i + 1] >= 0.0) {
                loop.contact(i + 1, down);
                loop.arc(i + 1, h[i + 1], y[i + 1], down, bend[i + 1]);
            }
        }
        
        loop.onBottom = false;
        loop.contact(count - 1, angle[count - 2] - HALF_PI);
        loop.arc(count - 1, h[count - 1], y[count - 1], angle[count - 2] - HALF_PI, Math.PI);
        
        for (int i = count - 2; i >= 0; i--) {
            double up = angle[i] + HALF_PI;
            double back = angle[i] + Math.PI;
            double from = i + 1 < count - 1 && bend[i + 1] > 0.0 ? loop.trim(bend[i + 1]) : 0.0;
            double to = length[i] - (i > 0 && bend[i] > 0.0 ? loop.trim(bend[i]) : 0.0);
            
            loop.line(i + 1, h[i + 1], y[i + 1], back, up, from, length[i] / 2.0);
            loop.line(i, h[i + 1], y[i + 1], back, up, length[i] / 2.0, to);
            
            if (i > 0 && bend[i] < 0.0) {
                loop.contact(i, up);
                loop.arc(i, h[i], y[i], up, -bend[i]);
            }
        }
        
        loop.arc(0, h[0], y[0], angle[0] + HALF_PI, Math.PI);
        
        int links = Math.max(2, 2 * (int) Math.round(loop.total / (2.0 * pitch)));
        loop.pitch = loop.total / links;
        return loop;
    }
    
    List<Piece> pieces() {
        return pieces;
    }
    
    Contact contact(int owner) {
        for (Contact contact : contacts) {
            if (contact.owner() == owner) {
                return contact;
            }
        }
        
        return null;
    }
    
    int blocks() {
        return centreH.length;
    }
    
    double total() {
        return total;
    }
    
    double pitch() {
        return pitch;
    }
    
    double centreH(int block) {
        return centreH[block];
    }
    
    double centreY(int block) {
        return centreY[block];
    }
    
    private double trim(double bend) {
        return radius * Math.tan(Math.abs(bend) / 2.0);
    }
    
    private void line(int owner, double fromH, double fromY, double direction, double normal, double from, double to) {
        if (to <= from) {
            return;
        }
        
        double startH = fromH + from * Math.cos(direction) + radius * Math.cos(normal);
        double startY = fromY + from * Math.sin(direction) + radius * Math.sin(normal);
        pieces.add(new Piece(owner, total, to - from, startH, startY, direction, 0.0));
        claimBottom(owner, to - from);
        total += to - from;
    }
    
    private void arc(int owner, double centreH, double centreY, double startAngle, double sweep) {
        if (sweep <= 0.0) {
            return;
        }
        
        pieces.add(new Piece(owner, total, radius * sweep, centreH, centreY, startAngle, radius));
        claimBottom(owner, radius * sweep);
        total += radius * sweep;
    }
    
    private void claimBottom(int owner, double length) {
        if (!onBottom) {
            return;
        }

        if (Double.isNaN(bottomFrom[owner])) {
            bottomFrom[owner] = total;
        }

        bottomTo[owner] = total + length;
    }

    double bottomFrom(int block) {
        return bottomFrom[block];
    }

    double bottomTo(int block) {
        return bottomTo[block];
    }

    double[] at(double u) {
        for (Piece piece : pieces) {
            if (u <= piece.start() + piece.length()) {
                double along = Math.max(0.0, u - piece.start());
                return new double[]{piece.h(along), piece.y(along)};
            }
        }

        Piece last = pieces.getLast();
        return new double[]{last.h(last.length()), last.y(last.length())};
    }

    private void contact(int owner, double angle) {
        contacts.add(new Contact(owner, total, angle));
    }
}