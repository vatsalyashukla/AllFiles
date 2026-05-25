import java.util.List;

public abstract class ProductSpecificFilter {
    public abstract List<Product> applyFilter(List<Product> filteredProducts);
    public List<Product> filter(List<Product> filteredProducts) {
        return applyFilter(filteredProducts);
    }
}
