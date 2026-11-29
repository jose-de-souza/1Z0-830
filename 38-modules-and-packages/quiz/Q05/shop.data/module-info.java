module shop.data {
    exports shop.data.pub;
    opens shop.data.conf to shop.audit;
}
