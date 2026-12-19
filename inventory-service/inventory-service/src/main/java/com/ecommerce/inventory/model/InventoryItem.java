package com.ecommerce.inventory.model;
import jakarta.persistence.*;

@Entity
@Table(name="inventory_items")
public class InventoryItem{
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;

    @Column(unique=true,nullable=false)
    private String skuCode;

    private int availableQuantity;

    public InventoryItem(){
    }

    public InventoryItem(String skuCode,int availableQuantity){
        this.skuCode=skuCode;
        this.availableQuantity=availableQuantity;
    }

    public Long getId(){ return id; }
    public String getSkuCode(){return skuCode;}
    public int getAvailableQuantity(){return availableQuantity;}

    public boolean hasEnoughStock(int requested){
        return this.availableQuantity>=requested;
    }

    public void deductStock(int requested){
        this.availableQuantity-=requested;
    }
}
