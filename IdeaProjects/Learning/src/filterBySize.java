import java.util.List;

public class filterBySize extends ProductSpecificFilter{
    public List<Product> applyFilter(List<Product> products) {
        return products.stream().filter(p->p.getSize()>p.getSize()).toList();
    }
}
