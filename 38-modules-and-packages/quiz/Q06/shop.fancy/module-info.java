module shop.fancy {
    requires shop.spi;

    provides shop.spi.Labeler with shop.fancy.FancyLabeler;
}
