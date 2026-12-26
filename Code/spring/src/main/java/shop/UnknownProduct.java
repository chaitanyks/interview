package shop;

class UnknownProduct extends RuntimeException {
    UnknownProduct(String product) { super(product); }
}
