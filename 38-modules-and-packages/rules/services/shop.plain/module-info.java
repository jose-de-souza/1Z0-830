module shop.plain {
    requires shop.spi;

    provides shop.spi.Labeler with shop.plain.PlainLabeler;
}
