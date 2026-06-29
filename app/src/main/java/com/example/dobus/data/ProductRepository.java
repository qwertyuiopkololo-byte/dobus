package com.example.dobus.data;

import com.example.dobus.model.Product;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class ProductRepository {
    private final List<Product> products = new ArrayList<>();

    public ProductRepository() {
        products.add(new Product("1", "Этикетка термо 58x40", "58x40", 0, 0, 0, Product.SECTION_NEW, true));
        products.add(new Product("2", "Этикетка термо 58x30", "58x30", 0, 0, 0, Product.SECTION_NEW, true));
        products.add(new Product("3", "Этикетка термо 40x30", "40x30", 0, 0, 0, Product.SECTION_NEW, true));
        products.add(new Product("4", "Этикетка термо 100x150", "100x150", 0, 0, 0, Product.SECTION_NEW, true));

        products.add(new Product("5", "Чековый принтер мобильный DBS PT-280", "PT-280", 8580, 12411, 31, Product.SECTION_SALE, true));
        products.add(new Product("6", "Фискальный регистратор MITSU 1-F вер.002", "MITSU-002", 33000, 39200, 16, Product.SECTION_SALE, false));
        products.add(new Product("7", "Фискальный регистратор MITSU 1-F вер.001", "MITSU-001", 25000, 31200, 20, Product.SECTION_SALE, false));
        products.add(new Product("17", "Весы CAS ER Junior", "ER Junior", 4990, 7800, 36, Product.SECTION_SALE, false));
        products.add(new Product("18", "Комплект маркировки OZON", "OZON-KIT", 12500, 13800, 9, Product.SECTION_SALE, false));
        products.add(new Product("19", "Комплект маркировки Wildberries", "WB-KIT", 11800, 13200, 11, Product.SECTION_SALE, false));
        products.add(new Product("20", "Термопринтер чеков Posiflex PP-6900", "PP-6900", 9800, 11500, 15, Product.SECTION_SALE, false));
        products.add(new Product("21", "Сканер штрих-кода Honeywell HH490", "HH490", 5200, 6500, 20, Product.SECTION_SALE, false));
        products.add(new Product("22", "POS-монитор 15\"", "POS-15", 8900, 10500, 15, Product.SECTION_SALE, true));

        products.add(new Product("8", "Денежный ящик APG", "APG-554", 3200, 0, 0, Product.SECTION_TOP, false));
        products.add(new Product("9", "Ручной запайщик пакетов FS-300", "FS-300", 2555, 0, 0, Product.SECTION_TOP, false));
        products.add(new Product("10", "POS-монитор 15\"", "POS-15", 8900, 0, 0, Product.SECTION_TOP, true));

        products.add(new Product("11", "Принтер этикеток TSC TE200", "TE200", 14500, 0, 0, Product.SECTION_VIEWED, false));
        products.add(new Product("12", "Вакуумный упаковщик DZ-400", "DZ-400", 22000, 0, 0, Product.SECTION_VIEWED, false));
        products.add(new Product("13", "Порционные весы CAS SW-1", "SW-1", 6800, 0, 0, Product.SECTION_VIEWED, false));

        products.add(new Product("14", "Сканер штрих-кода Honeywell", "HH490", 5200, 0, 0, Product.SECTION_POPULAR, false));
        products.add(new Product("15", "Термопринтер чеков Posiflex", "PP-6900", 11200, 0, 0, Product.SECTION_POPULAR, false));
        products.add(new Product("16", "Весы торговые CAS ER Plus", "ER Plus", 8900, 0, 0, Product.SECTION_POPULAR, false));
    }

    public Product getById(String id) {
        for (Product p : products) {
            if (p.getId().equals(id)) return p;
        }
        return null;
    }

    public List<Product> getBySection(String section) {
        List<Product> result = new ArrayList<>();
        for (Product p : products) {
            if (p.getSection().equals(section)) result.add(p);
        }
        return result;
    }

    public List<Product> getAllSorted(String sortOrder) {
        List<Product> copy = new ArrayList<>(products);
        Comparator<Product> comparator;
        switch (sortOrder) {
            case SessionManager.SORT_PRICE_DESC:
                comparator = (a, b) -> Double.compare(b.getPrice(), a.getPrice());
                break;
            case SessionManager.SORT_NAME_ASC:
                comparator = (a, b) -> a.getName().compareToIgnoreCase(b.getName());
                break;
            case SessionManager.SORT_NAME_DESC:
                comparator = (a, b) -> b.getName().compareToIgnoreCase(a.getName());
                break;
            default:
                comparator = (a, b) -> Double.compare(a.getPrice(), b.getPrice());
                break;
        }
        Collections.sort(copy, comparator);
        return copy;
    }

    public List<String> getCategoryNames() {
        List<String> categories = new ArrayList<>();
        categories.add("Весовое оборудование");
        categories.add("Кассовое оборудование");
        categories.add("POS-терминалы");
        categories.add("Упаковочное оборудование");
        categories.add("Маркировка и этикетки");
        categories.add("Расходные материалы");
        return categories;
    }
}
