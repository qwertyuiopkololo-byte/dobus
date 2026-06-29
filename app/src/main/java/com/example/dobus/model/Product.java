package com.example.dobus.model;

public class Product {
    public static final String SECTION_NEW = "new";
    public static final String SECTION_SALE = "sale";
    public static final String SECTION_TOP = "top";
    public static final String SECTION_VIEWED = "viewed";
    public static final String SECTION_POPULAR = "popular";

    private final String id;
    private final String name;
    private final String model;
    private final double price;
    private final double oldPrice;
    private final int discountPercent;
    private final String section;
    private final boolean onOrder;

    public Product(String id, String name, String model, double price, double oldPrice,
                   int discountPercent, String section, boolean onOrder) {
        this.id = id;
        this.name = name;
        this.model = model;
        this.price = price;
        this.oldPrice = oldPrice;
        this.discountPercent = discountPercent;
        this.section = section;
        this.onOrder = onOrder;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getModel() { return model; }
    public double getPrice() { return price; }
    public double getOldPrice() { return oldPrice; }
    public int getDiscountPercent() { return discountPercent; }
    public String getSection() { return section; }
    public boolean isOnOrder() { return onOrder; }
    public boolean hasDiscount() { return discountPercent > 0; }
}
