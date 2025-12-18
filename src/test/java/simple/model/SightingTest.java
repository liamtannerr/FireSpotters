package simple.model;

import org.tinylog.Logger;
import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;


public class SightingTest {
	
	@Test
	void constructorAndGettersTest() {
		
		Sighting sighting = new Sighting("Duncan", "Liam Tanner", Sighting.Status.BURNING, 10, "14:35:57", "2025-06-05");
		
		Logger.info("Testing Constrcutor and Getters: ");
		assertEquals("Duncan", sighting.getNearestTown());
		assertEquals("Liam Tanner", sighting.getSightedBy());
		assertEquals("Burning", sighting.getCurrentStatus());
		assertEquals(10, sighting.getSize());
		assertEquals("14:35:57", sighting.getTime());
		assertEquals("2025-06-05", sighting.getDate());
		Logger.info("Test passed");


	}
	
	@Test
	void settersTest() {
		Sighting sighting = new Sighting();
		
		sighting.setNearestTown("Victoria");
		sighting.setSightedBy("Jane Doe");
		sighting.setCurrentStatus(Sighting.Status.SMOKY);
		sighting.setSize(1);
		sighting.setTime("00:00:00");
		sighting.setDate("2000-01-01");
		
		Logger.info("Testing Setters: ");
		assertEquals("Victoria", sighting.getNearestTown());
		assertEquals("Jane Doe", sighting.getSightedBy());
		assertEquals("Smokey", sighting.getCurrentStatus());
		assertEquals(1, sighting.getSize());
		assertEquals("00:00:00", sighting.getTime());
		assertEquals("2000-01-01", sighting.getDate());
		Logger.info("Test passed");

	}
	
	
	@Test
	void equalsTest() {
		Sighting sighting1 = new Sighting("Duncan", "Liam Tanner", Sighting.Status.NONACTIVE, 10, "14:35:57", "2025-06-05");
		Sighting sighting2 = new Sighting("Duncan", "Liam Tanner", Sighting.Status.NONACTIVE, 10, "14:35:57", "2025-06-05");
		
		Logger.info("Testing two equivalent sightings");
		assertTrue(sighting1.equals(sighting2));
		Logger.info("Test passed");

		sighting2.setNearestTown("Nanaimo"); 
		
		Logger.info("Testing two different sightings");
		assertTrue(!sighting1.equals(sighting2));
		Logger.info("Test passed");
		
	}
	
	void equalListOfSightingsTest() {
		Sighting sighting1 = new Sighting("Duncan", "Liam Tanner", Sighting.Status.BURNING, 10, "14:35:57", "2025-06-05");
		Sighting sighting2 = new Sighting("Duncan", "Liam Tanner", Sighting.Status.BURNING, 10, "14:35:57", "2025-06-05");
		
		List <Sighting> sightings = new ArrayList <> ();
		
		sightings.add(sighting1);
		sightings.add(sighting2);
		
		Logger.info("Testing List of 2 sightings: ");
		assertTrue(sightings.get(0).equals(sighting1));
		assertTrue(sightings.get(1).equals(sighting2));
		Logger.info("Test passed");



	}
	
}
