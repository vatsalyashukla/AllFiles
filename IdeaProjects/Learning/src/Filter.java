import java.util.ArrayList;
import java.util.List;

public class Filter {
    public List<Product>findByColor(String Color,List<Product> products){
        List<Product> filteredProducts = products.stream().filter(p->p.getColor().equals(Color)).toList();
        return filteredProducts;
    }

}
