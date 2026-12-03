package il.ac.tau.cs.software1.pacman;

import il.ac.tau.cs.software1.components.ImageComponent;
import il.ac.tau.cs.software1.core.*;
import il.ac.tau.cs.software1.inventory.Collectible;
import il.ac.tau.cs.software1.inventory.InventoryComponent;
import il.ac.tau.cs.software1.inventory.NaiveInventory;
import il.ac.tau.cs.software1.math.Vector2;

public class PacmanPlayer extends PacmanGameObject {
		
	protected int score = 0;
	private InventoryComponent inventComp;
	
	
	
	public PacmanPlayer(PacmanGridComponent initialPosition) {
		super(initialPosition);
		imageComponent = new ImageComponent("player");
		inventComp = new InventoryComponent();
//		transformComponent.scale.multiply(2.f);
	}

	@Override
	public void update() {		
		gridComponent.x += (int)velocityComponent.velocity.x;
		gridComponent.y += (int)velocityComponent.velocity.y;
		if (gridComponent.x < 0) gridComponent.x = PacmanConstants.gridWidth - 1;
		if (gridComponent.x >= PacmanConstants.gridWidth) gridComponent.x = 0;
		if (gridComponent.y < 0) gridComponent.y = PacmanConstants.gridHeight - 1;
		if (gridComponent.y >= PacmanConstants.gridHeight) gridComponent.y = 0;
		this.snapTransformToGrid();
	}
	
	@Override
	public void onHit(GameObject other) {
		// No matter what, stop moving in a penetrating direction
		// After making a step and entering into collision, return one step back - and stop moving		
		if (other instanceof PacmanObstacle) {
			velocityComponent.velocity.x *= -1.f;
			velocityComponent.velocity.y *= -1.f;
			this.update();
			velocityComponent.velocity = new Vector2();
		}
		
		else if (other instanceof PacmanBonus) {
			PacmanBonus bonus = (PacmanBonus) other;
			
			// Instead of eating (destroying) the bonus, the player should stash it in the inventory,
			// but only if it is not too heavy to carry. See the assignment for the exact rules.

			//check if not too heavy
			float bonusWeight = ((PacmanBonusDot) bonus).getWeight();
			NaiveInventory naiveInventory =  (NaiveInventory) inventComp.getInventory();
			float totWeight = naiveInventory.getTotalWeight();
			float maxWeight = inventComp.getMaxWeight();


			if (bonusWeight + totWeight <= maxWeight){
				// can take it
				addScore(bonus.bonusScore);
				//added score 

				Collectible collectible = (Collectible) other;
				naiveInventory.collect(collectible);
				//collected
				bonus.getTransformComponent().position = inventComp.getInventoryPosition();
				
				
			}
			
		
			
			// Hint: every PacmanBonus is also a Collectible
			
		}
	}
	
	public InventoryComponent getInventoryComponent() {
		return inventComp;
	}
	
	public void addScore(int bonus) {
		score += bonus;
		System.out.println("Score: " + String.valueOf(score));
	}
	
	public int getScore() {
		return score;
	}
}
