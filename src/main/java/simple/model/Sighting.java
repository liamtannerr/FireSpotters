package simple.model;

import java.sql.Time;
import java.sql.Date;

/**
 * 
 * @author ltanner
 * Sighting class to represent a single instance of a wildfire sighting.
 */

public class Sighting {
	
	
	public enum Status {
	SMOKY,
	BURNING,
	NONACTIVE
	}
	
	private String nearestTown;
	private String sightedBy;
	private Status currentStatus;
	private int size;
	private Time time;
	private Date date;
	
	public Sighting () {}
	
	/**
	 * 
	 * @param town
	 * @param sighted
	 * @param status
	 * @param size
	 * @param time
	 * @param date
	 * 
	 */
	public Sighting (String nearestTown, String sighted, Status status, int size, String time, String date) {
		this.nearestTown = nearestTown;
		this.sightedBy = sighted;
		this.currentStatus = status;
		this.size = size;
		Date sqlDate = Date.valueOf(date);
		Time sqlTime = Time.valueOf(time);
		this.time = sqlTime;
		this.date = sqlDate;
	}
	
	/**
	 * 
	 * @param nearestTown
	 */
	public void setNearestTown (String nearestTown) {
		this.nearestTown = nearestTown;
	}
	
	/**
	 * 
	 * @return nearestTown
	 */
	public String getNearestTown () {
		return this.nearestTown; 
	}
	
	/**
	 * 
	 * @param sighted
	 */
	public void setSightedBy (String sighted) {
		this.sightedBy = sighted;
	}
	
	
	/**
	 * 
	 * @return sightedBy
	 */
	public String getSightedBy () {
		return this.sightedBy;
	}
	
	/**
	 * 
	 * @param status
	 */
	public void setCurrentStatus (Status status) {
		this.currentStatus = status;
	}
	
	/**
	 * 
	 * @return currentStatus
	 */
	public Status getCurrentStatus () {
		return this.currentStatus;

	}
	
	/**
	 * 
	 * @return currentStatus displayable string
	 */
	public String getDisplayCurrentStatus () {
		String displayString;
		switch (this.currentStatus) {
			case BURNING:
				displayString = "actively burning";
				break;
			case SMOKY:
				displayString = "still smoking";
				break;
			case NONACTIVE:
				displayString = "no longer active";
				break;
			default:
				displayString = this.currentStatus.toString().toLowerCase();		
		}
		return displayString;
	}
	
	/**
	 * 
	 * @param size
	 */
	public void setSize (int size) {
		this.size = size;
	}
	/**
	 * 
	 * @return size
	 */
	public int getSize () {
		return this.size;
	}
	
	/**
	 * 
	 * @param time
	 */
	public void setTime (String time) {
		Time sqlTime = Time.valueOf(time);
		this.time = sqlTime;
	}
	
	/**
	 * 
	 * @return time cast to a string
	 */
	public String getTime () {
		return this.time.toString();
	}
	
	/**
	 * 
	 * @param date
	 */
	public void setDate (String date) {
		Date sqlDate = Date.valueOf(date);
		this.date = sqlDate;
	}
	
	/**
	 * 
	 * @return date cast to a string
	 */
	public String getDate () {
		return this.date.toString(); 
	}
	
	/**
	 * Equals method for determining the equality of two sighting objects
	 * @param object
	 */
	@Override
	public boolean equals (Object object) {
		
		if (this == object) return true;
		if (object == null || getClass() != object.getClass()) return false;
		
		Sighting sighting = (Sighting) object;
		
		return this.getNearestTown().equals(sighting.getNearestTown())
			&& this.getSightedBy().equals(sighting.getSightedBy())
			&& this.getCurrentStatus().equals(sighting.getCurrentStatus())
			&& this.getSize() == sighting.getSize()
			&& this.getTime().equals(sighting.getTime())
			&& this.getDate().equals(sighting.getDate());
	}
	
}