package IGoByJake.quicreate.boss.rat;

/** Build-only: lets the tests see what he sells. */
public final class HoardPrice {
    private HoardPrice() {
    }

    public static net.minecraft.world.item.trading.MerchantOffers offers() {
        return RatTrades.offers();
    }
}
