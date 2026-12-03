package main

import (
	"errors"
	"fmt"
	"strings"
)

type Item struct {
	ID       int
	Name     string
	Quantity int
	Price    float64
}

type Inventory struct {
	Items []Item
}

// Add a new item
func (inv *Inventory) AddItem(item Item) error {
	if item.ID <= 0 {
		return errors.New("ID must be positive")
	}
	if strings.TrimSpace(item.Name) == "" {
		return errors.New("item name cannot be empty")
	}
	if item.Quantity <= 0 {
		return errors.New("quantity must be positive")
	}
	if item.Price <= 0 {
		return errors.New("price must be positive")
	}

	for _, existing := range inv.Items {
		if existing.ID == item.ID {
			return errors.New("item ID already exists")
		}
	}

	item.Name = strings.TrimSpace(item.Name)
	inv.Items = append(inv.Items, item)
	return nil
}

// Update an existing item
func (inv *Inventory) UpdateItem(id int, name string, quantity int, price float64) error {
	if strings.TrimSpace(name) == "" || quantity <= 0 || price <= 0 {
		return errors.New("invalid item details")
	}

	for i := range inv.Items {
		if inv.Items[i].ID == id {
			inv.Items[i].Name = strings.TrimSpace(name)
			inv.Items[i].Quantity = quantity
			inv.Items[i].Price = price
			return nil
		}
	}

	return errors.New("item not found")
}

// Remove an item
func (inv *Inventory) RemoveItem(id int) error {
	for i, item := range inv.Items {
		if item.ID == id {
			inv.Items = append(inv.Items[:i], inv.Items[i+1:]...)
			return nil
		}
	}

	return errors.New("item not found")
}

// Inventory summary
type Summary struct {
	TotalItems    int
	TotalQuantity int
	TotalValue    float64
}

// Calculate summary using a goroutine and channel
func CalculateSummary(items []Item) Summary {
	result := make(chan Summary)

	go func() {
		var s Summary
		s.TotalItems = len(items)

		for _, item := range items {
			s.TotalQuantity += item.Quantity
			s.TotalValue += float64(item.Quantity) * item.Price
		}

		result <- s
	}()

	return <-result
}

// Display inventory
func (inv *Inventory) Display() {
	fmt.Println("\n--- INVENTORY ---")
	for _, item := range inv.Items {
		fmt.Printf("ID: %d | Name: %s | Quantity: %d | Price: %.2f\n",
			item.ID, item.Name, item.Quantity, item.Price)
	}
}

func main() {
	inv := Inventory{}

	// Add items
	err := inv.AddItem(Item{1, "Laptop", 10, 50000})
	if err != nil {
		fmt.Println("Error:", err)
	}

	err = inv.AddItem(Item{2, "Mouse", 20, 500})
	if err != nil {
		fmt.Println("Error:", err)
	}

	// Update item
	err = inv.UpdateItem(2, "Wireless Mouse", 15, 800)
	if err != nil {
		fmt.Println("Error:", err)
	}

	// Remove item
	err = inv.RemoveItem(1)
	if err != nil {
		fmt.Println("Error:", err)
	}

	inv.Display()

	// Calculate summary concurrently
	summary := CalculateSummary(inv.Items)

	fmt.Println("\n--- INVENTORY SUMMARY ---")
	fmt.Println("Total Items:", summary.TotalItems)
	fmt.Println("Total Quantity:", summary.TotalQuantity)
	fmt.Printf("Total Value: %.2f\n", summary.TotalValue)
}
