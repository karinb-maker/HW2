package il.ac.tau.cs.software1.inventory;

/*
 * A simple array-based Inventory (Question 6).
 */
public class NaiveInventory implements Inventory {

	private static final int INITIAL_CAPACITY = 100;
	private int count;
	private Collectible[] arr;

	

	public NaiveInventory() {
		 this.count =0;
		 this.arr = new Collectible[INITIAL_CAPACITY];
	}

	@Override
	public void collect(Collectible collectible) {
		if (count < arr.length){
			arr[count] = collectible;
			count++;
		}
		else{
			Collectible[] arrNew = new Collectible[count*2];
			for (int i=0; i< count; i++){
				arrNew[i] = arr[i];

			}
			arrNew[count] = collectible;
			count++;
			this.arr = arrNew;
			
		}
	}

	@Override
	public float getTotalWeight() {
		float weight =0;
		for (Collectible c: arr){
			if (c!= null)
			weight += c.getWeight();
		}
		return weight;}
	
	@Override
	public int getCurrentCount() {
		return count;
	}

	// Returns the array of Collectibles that is stored in the field of this class
	public Collectible[] getCollArr() {
		return arr;
	}
}
