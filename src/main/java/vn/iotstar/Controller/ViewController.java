package vn.iotstar.Controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ViewController {

    @GetMapping("/")
    public String home() {
        return "home";
    }

    @GetMapping("/rest/categories")
    public String restCategories() {
        return "rest/categories";
    }

    @GetMapping("/rest/products")
    public String restProducts() {
        return "rest/products";
    }

    @GetMapping("/graphql-ui/categories")
    public String graphqlCategories() {
        return "graphql/categories";
    }

    @GetMapping("/graphql-ui/products")
    public String graphqlProducts() {
        return "graphql/products";
    }
}
