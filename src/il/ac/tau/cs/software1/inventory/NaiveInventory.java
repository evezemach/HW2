package il.ac.tau.cs.software1.inventory;

/*
 * A simple array-based Inventory (Question 6).
 */
public class NaiveInventory implements Inventory {

	private static final int INITIAL_CAPACITY = 100;
	private Collectible[] inventory;
	private int items;

	public NaiveInventory() {
		inventory = new Collectible[INITIAL_CAPACITY];
	}

	@Override
	public void collect(Collectible collectible) {
		items++;
		int inventoryLength = inventory.length;
		if (items > inventoryLength){	
			Collectible[] inventoryNew =new Collectible[inventoryLength*2];
			for (int i=0 ; i<inventory.length ; i++){
				inventoryNew[i] = inventory[i];
			}
			inventory = inventoryNew;
		}
		inventory[items-1]=collectible;
	}

	@Override
	public float getTotalWeight() {
		float sum = 0;
		for (int i=0 ; i<items ; i++){
			sum += inventory[i].getWeight();
		}
		return sum;
	}

	@Override
	public int getCurrentCount() {
		return items;
	}

	// Returns the array of Collectibles that is stored in the field of this class
	public Collectible[] getCollArr() {
		return inventory;
	}
}
