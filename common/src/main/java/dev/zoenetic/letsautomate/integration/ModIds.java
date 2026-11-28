package dev.zoenetic.letsautomate.integration;

public final class ModIds {

    public static final String CREATE = "create";

    public static final String FARM_AND_CHARM = "farm_and_charm";

    // TODO(zoe): add one per milestone, each read out of that mod's own
    // META-INF/neoforge.mods.toml rather than guessed, and mirrored into
    // neoforge.mods.toml as an optional dependency at the same time:
    //   M3 bakery, candlelight
    //   M4 meadow
    //   M5 herbalbrews
    //   M6 brewery
    //   M7 vinery
    //   M8 Lili's Pottery
    //   M9 beachparty, wilder nature, wok & bowl

    private ModIds() {
    }
}
