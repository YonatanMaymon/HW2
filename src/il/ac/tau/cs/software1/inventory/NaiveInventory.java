package il.ac.tau.cs.software1.inventory;

/*
 * A simple array-based Inventory (Question 6).
 */
public class NaiveInventory implements Inventory {

	private static final int INITIAL_CAPACITY = 100;

	Collectible[] inventory;
	int itemCount;

	public NaiveInventory() {
		inventory = new Collectible[INITIAL_CAPACITY];
		itemCount = 0;
	}

	@Override
	public void collect(Collectible collectible) {
		if (itemCount >= inventory.length)
			extendInventory();
		inventory[itemCount++] = collectible;
	}

	private void extendInventory() {
		Collectible[] extendedInventory = new Collectible[inventory.length * 2];
		for (int i = 0; i < inventory.length; i++) {
			extendedInventory[i] = inventory[i];
		}
		inventory = extendedInventory;
	}

	@Override
	public float getTotalWeight() {
		float sum = 0f;
		for (Collectible item : inventory) {
			sum += (item != null) ? item.getWeight() : 0;
		}
		return sum;
	}

	@Override
	public int getCurrentCount() {
		return itemCount;
	}

	// Returns the array of Collectibles that is stored in the field of this class
	public Collectible[] getCollArr() {
		return inventory;
	}
}
