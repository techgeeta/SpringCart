package codex_rishi.ecom_spring.controller;

import codex_rishi.ecom_spring.model.Product;
import codex_rishi.ecom_spring.service.Productservice;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@CrossOrigin
@RequestMapping("/api")

public class Productcontroller {
    private static final Logger logger = LoggerFactory.getLogger(Productcontroller.class);
    @Autowired
    private Productservice service;

@GetMapping("/products")                    // PUBLIC   -->> Home page
    public List<Product> getallproducts()
    {
        return service.getallproducts();
    }

    @GetMapping("/productdetails/{id}")       // PUBLIC  --> Product details page
    public Product getProduct(@PathVariable int id)
    {
       return service.getProductByID(id);
    }




    @PostMapping("/addproduct")         // protect it admin
    public ResponseEntity<?> addproduct(@RequestPart Product product,
                                        @RequestPart MultipartFile imagefile) {
        try {
            Product product1 = service.addproduct(product, imagefile);
            return new ResponseEntity<>(product1, HttpStatus.CREATED);
        }
        catch(Exception e)
        {
            e.printStackTrace();
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }

    }

    @GetMapping("/product/{productid}/image")         // PUBLIC      --> fetching image
    public ResponseEntity<byte[]> getimagebyproductid(@PathVariable int productid) {
        Product product = service.getProductByID(productid);
        if (product == null || product.getImagedata() == null) {
            return ResponseEntity.notFound().build();
        }
        String contentType = product.getImagetype() != null ? product.getImagetype() : MediaType.IMAGE_JPEG_VALUE;
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .body(product.getImagedata());
    }

    @PutMapping("/productupdate/{id}")   // protect it admin   --> update product
    public ResponseEntity<String> updateproduct(@PathVariable int id, @RequestPart Product product, @RequestPart(required = false) MultipartFile imagefile) throws IOException {
        logger.info("PUT /productupdate/{} called", id);
        Product product1 = service.updateproduct(id, product, imagefile);
        if (product1 != null) {
            return new ResponseEntity<>("Product updated successfully", HttpStatus.OK);
        } else {
            return new ResponseEntity<>("Product not found", HttpStatus.NOT_FOUND);
        }
    }

    // Allow POST for update as well (for Postman or clients that can't send PUT with multipart)
    @PostMapping("/productupdate/{id}")
    public ResponseEntity<String> updateproductPost(@PathVariable int id, @RequestPart Product product, @RequestPart(required = false) MultipartFile imagefile) throws IOException {
        logger.info("POST /productupdate/{} called", id);
        Product product1 = service.updateproduct(id, product, imagefile);
        if (product1 != null) {
            return new ResponseEntity<>("Product updated successfully", HttpStatus.OK);
        } else {
            return new ResponseEntity<>("Product not found", HttpStatus.NOT_FOUND);
        }
    }


    @PutMapping("/product/{id}/price")
    public ResponseEntity<?> updatePricePut(@PathVariable int id, @RequestBody(required = false) Map<String, Object> body, @RequestParam(required = false) BigDecimal price) {
        BigDecimal newPrice = price;
        if (newPrice == null && body != null && body.containsKey("price")) {
            newPrice = new BigDecimal(body.get("price").toString());
        }
        if (newPrice == null) {
            return ResponseEntity.badRequest().body("Price must be provided in request body or as parameter.");
        }
        try {
            Product updated = service.updatePrice(id, newPrice);
            if (updated != null) {
                return ResponseEntity.ok(updated);
            } else {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Product not found");
            }
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PatchMapping("/product/{id}/price")
    public ResponseEntity<?> updatePricePatch(@PathVariable int id, @RequestBody(required = false) Map<String, Object> body, @RequestParam(required = false) BigDecimal price) {
        return updatePricePut(id, body, price);
    }

    @DeleteMapping("/product/{id}")      // protect it admin
    public ResponseEntity<String> deleteproduct(@PathVariable int id) {
        Product product = service.getProductByID(id);
        if (product != null) {
            service.deleteproduct(id);
            return new ResponseEntity<>("Product deleted successfully", HttpStatus.OK);
        }
        else
        {
            return new ResponseEntity<>("Product not found", HttpStatus.NOT_FOUND);
        }
    }
    @RequestMapping("/products/search")  // PUBLIC
    public ResponseEntity<List<Product>>searchproducts(@RequestParam String keyword)
    {
        List<Product>products=service.searchproduct(keyword);
        logger.info("Searching with keyword: {}", keyword);
        return new ResponseEntity<>(products, HttpStatus.OK);
    }


    @GetMapping("/New-Arrival")            // PUBLIC
    public List<Product> newarrival()
    {
        return service.newarrival();
    }





}
