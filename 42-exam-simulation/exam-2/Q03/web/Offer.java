package web;

import store.Item;

public class Offer extends Item {
    int a() { return price; }
    int b() { return weight; }
    int c() { return stock; }
    int d(Item other) { return other.weight; }
    int e(Offer other) { return other.weight; }
}
