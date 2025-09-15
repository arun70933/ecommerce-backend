package com.springBoot.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.springBoot.model.Product;

import com.springBoot.service.ProductService;

import java.io.IOException;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestPart;


@RestController
@CrossOrigin
@RequestMapping("/api")
@SpringBootApplication(exclude = SecurityAutoConfiguration.class)

public class ProductController {


	@Autowired
	ProductService service;

  
	@RequestMapping("/")
	public String greet() {
		return "Hello World";
	}
	
	@GetMapping("/products")
	public List<Product> getAllProducts() {
		return service.getAllProducts();
	}
	@GetMapping("/product/{id}")
	public Product getProduct(@PathVariable int id) {
		return service.getProductById(id);
	}
	@PostMapping("/product")
	public Product addProduct(@RequestPart Product product,
							 @RequestPart MultipartFile  imageFile) {
		try {
			return service.addProduct(product,imageFile);
		}catch(Exception e) {
			e.printStackTrace();
		}
		return product;
	}
	
	@GetMapping("/product/{productId}/image")
	public ResponseEntity<byte[]> getImageByProductId(@PathVariable int productId) {
	    Product product = service.getProductById(productId);

	    if (product == null || product.getImageDate() == null) {
	        return ResponseEntity.notFound().build(); // no product or no image
	    }

	    String type = product.getImageType();
	    if (type == null || type.isEmpty()) {
	        type = "application/octet-stream"; // default MIME type
	    }

	    return ResponseEntity.ok()
	            .contentType(MediaType.valueOf(type))
	            .body(product.getImageDate());
	}
	
	@PutMapping("/product/{id}")
	public ResponseEntity<String> UpdateProduct(@PathVariable int id, @RequestPart Product product,
												@RequestPart MultipartFile imageFile){
		Product product1 = null;
		try {
			product1 = service.updateProduct(id,product,imageFile);
		} catch (IOException e) {
			// TODO Auto-generated catch block
			return new ResponseEntity<>("Failed to update",HttpStatus.BAD_REQUEST);

			
		}
		if(product1 !=null) {
			String body;
			return new ResponseEntity<>("Updated", HttpStatus.OK);
		}
		else {
			return new ResponseEntity<>("Failed to update",HttpStatus.BAD_REQUEST);
		}
	}
	
	@DeleteMapping("/product/{id}")
	public ResponseEntity<String> deleteProduct(@PathVariable int id){
		Product product=service.getProductById(id);
		if(product !=null) {
			service.deleteProduct(id);
			return new ResponseEntity<>("Deleted",HttpStatus.OK);
		}else {
			return new ResponseEntity<>("Product not found",HttpStatus.NOT_FOUND);
		}
	}
	
	@GetMapping("/products/search")
	public List<Product> searchProduct(@RequestParam String keyword){
		return service.searchProducts(keyword);
	}

	
}

