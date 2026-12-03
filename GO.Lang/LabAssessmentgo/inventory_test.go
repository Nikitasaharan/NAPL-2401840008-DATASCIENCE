package main

import "testing"

func TestAddItem(t *testing.T) {
	inv := Inventory{}

	err := inv.AddItem(Item{1, "Laptop", 5, 50000})
	if err != nil {
		t.Errorf("AddItem failed: %v", err)
	}

	if len(inv.Items) != 1 {
		t.Errorf("Expected 1 item, got %d", len(inv.Items))
	}
}

func TestAddDuplicateItem(t *testing.T) {
	inv := Inventory{}

	inv.AddItem(Item{1, "Laptop", 5, 50000})
	err := inv.AddItem(Item{1, "Mouse", 2, 500})

	if err == nil {
		t.Error("Expected duplicate ID error")
	}
}

func TestUpdateItem(t *testing.T) {
	inv := Inventory{}
	inv.AddItem(Item{1, "Laptop", 5, 50000})

	err := inv.UpdateItem(1, "Gaming Laptop", 10, 60000)
	if err != nil {
		t.Fatalf("UpdateItem failed: %v", err)
	}

	if inv.Items[0].Name != "Gaming Laptop" {
		t.Error("Item name was not updated")
	}
}

func TestRemoveItem(t *testing.T) {
	inv := Inventory{}
	inv.AddItem(Item{1, "Laptop", 5, 50000})

	err := inv.RemoveItem(1)
	if err != nil {
		t.Fatalf("RemoveItem failed: %v", err)
	}

	if len(inv.Items) != 0 {
		t.Error("Item was not removed")
	}
}

func TestCalculateSummary(t *testing.T) {
	items := []Item{
		{1, "Laptop", 2, 50000},
		{2, "Mouse", 3, 500},
	}

	summary := CalculateSummary(items)

	if summary.TotalItems != 2 {
		t.Errorf("Expected 2 items, got %d", summary.TotalItems)
	}

	if summary.TotalQuantity != 5 {
		t.Errorf("Expected quantity 5, got %d", summary.TotalQuantity)
	}

	if summary.TotalValue != 101500 {
		t.Errorf("Expected value 101500, got %.2f", summary.TotalValue)
	}
}
