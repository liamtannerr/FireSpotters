package simple.service;

import java.sql.SQLException;

import org.nfis.db.*;
import org.tinylog.Logger;

import javax.naming.NamingException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import simple.constants.*;
import simple.model.*;
import simple.model.Sighting.Status;

/**
 *The SightingService class provides database access and operations.
 *It uses a connection manager to execute CRUD operations against the sightings table.
 * @author ltanner
 */
public class SightingService {
	
	
	//Sql queries for prepared statements

	
	private static TomcatConnectionManager manager;
	
	/**
	 * Initializes the connection manager using JNDI context and resource name.
	 * @throws NamingException
	 */
	public SightingService () throws NamingException {
		try {
		//Using org.nfis.db
			manager = new TomcatConnectionManager(constants.NAMING_CONTEXT, constants.DB_RESOURCE);
		} catch (NamingException e) {
			Logger.error("Failed to create new Tomcat Connection Manager");
			throw e;
		} 
	}
	
	public SightingService(TomcatConnectionManager manager) {
		SightingService.manager = manager;
	}
	

	/**
	 * Returns a connection from the connection pool.
	 * @return a connection to the database
	 * @throws SQLException 
	 */
	protected Connection getConnection () throws SQLException {
			Connection conn = manager.getConnection();
			return conn;
    }
	/**
	 * Inserts a new sighting record into the database.
	 * @param sighting
	 * @throws SQLException
	 */
	public void insertSighting (Sighting sighting) throws SQLException {
		
		//Get a database connection
		try (Connection connection = getConnection(); PreparedStatement preparedStatement = connection.prepareStatement(constants.INSERT_SIGHTING_SQL)){
			
			//Set prepared statement variables
			preparedStatement.setString(1, sighting.getNearestTown());
			preparedStatement.setString(2, sighting.getSightedBy());
			preparedStatement.setString(3, sighting.getCurrentStatus().name().toLowerCase());
			preparedStatement.setInt(4, sighting.getSize());
			preparedStatement.setTime(5, java.sql.Time.valueOf(sighting.getTime()));
			preparedStatement.setDate(6, java.sql.Date.valueOf(sighting.getDate()));
			
			//Execute query
            Logger.info(preparedStatement);
			preparedStatement.executeUpdate();
		} catch (SQLException e) {
			//Log and re-throw the error
			Logger.error("SightingService.insertSighting: Failed to insert sighting for {} at {} {} {}", sighting.getSightedBy(), sighting.getTime(), sighting.getDate(), e);
			throw e;
		}
	}
	
	/**
	 * Updates the town of a sighting based on person, time, and date.
	 * @param nearestTown
	 * @param sightedBy
	 * @param time
	 * @param date
	 * @throws SQLException
	 */
	public void updateSighting (String nearestTown, String sightedBy, java.sql.Time time, java.sql.Date date) throws SQLException{
		
		//Get a database connection
		try (Connection connection = getConnection(); PreparedStatement preparedStatement = connection.prepareStatement(constants.UPDATE_SIGHTING_SQL)){
			
			//Set prepared statement variables
			preparedStatement.setString(1, nearestTown);
			preparedStatement.setString(2, sightedBy);
			preparedStatement.setTime(3, time);
			preparedStatement.setDate(4, date);
			
			//Execute query
            Logger.info(preparedStatement);
			preparedStatement.executeUpdate();
		} catch (SQLException e) {
			//Log and re-throw the error
			Logger.error("SightingService.updateSighting: Failed to update sighting for {} at {} {} {}", sightedBy, time, date, e);
			throw e;
		}
		
	}
	
	
	/**
	 * Deletes a sighting based on person, time, and date.
	 * @param sightedBy
	 * @param time
	 * @param date
	 * @throws SQLException
	 */
	public void deleteSighting (String sightedBy, java.sql.Time time, java.sql.Date date) throws SQLException{
		
		//Get a database connection
		try (Connection connection = getConnection(); PreparedStatement preparedStatement = connection.prepareStatement(constants.DELETE_SIGHTING_SQL)){
			
			//Set prepared statement variables
			preparedStatement.setString(1, sightedBy);
			preparedStatement.setTime(2,time);
			preparedStatement.setDate(3, date);
			
			//Execute query
            Logger.info(preparedStatement);
			preparedStatement.executeUpdate();
		} catch (SQLException e) {
			//Log and re-throw the error
			Logger.error("SightingService.deleteSighting: Failed to delete sighting for {} at {} {} {}", sightedBy, time, date, e);
			throw e;
		}
		
	}
	
	/**
	 * Retrieves all sightings made by a specific person.
	 * @param sightedBy
	 * @param time
	 * @param date
	 * @return A single sighting object
	 * @throws SQLException
	 */
	public ArrayList <Sighting> selectByPerson (String sightedBy) throws SQLException{
		
		ArrayList <Sighting> sightings = new ArrayList<>();

		//Get a database connection
		try(Connection connection = getConnection(); PreparedStatement preparedStatement = connection.prepareStatement(constants.SELECT_SIGHTING_BY_PERSON);){
			
			//Set prepared statement variables
			preparedStatement.setString(1, sightedBy);
			
			//Execute query
            System.out.println(preparedStatement);
            Logger.info(preparedStatement);
            ResultSet rs = preparedStatement.executeQuery();
            //Process the resulting set from the query
            while(rs.next()) {
				String nearestTown = rs.getString(constants.PLACE);
				//Cast data to appropriate types
            	Sighting.Status currentStatus = Status.valueOf(rs.getString(constants.STATUS).toUpperCase());
            	int size = rs.getInt(constants.SIZE);
            	String time = rs.getTime(constants.TIME).toString();
            	String date = rs.getDate(constants.DATE).toString();
            	
            	sightings.add(new Sighting(nearestTown, sightedBy, currentStatus, size, time, date));
            } 
            
          }catch (SQLException e) {
  			//Log and re-throw the error
  			Logger.error("SightingService.selectByPerson: Failed to search for sightings by {}", sightedBy);
  			throw e;
          }
           
		return sightings;
	}
	
	/**
	 * Retrieves all sighting records in the database.
	 * @return A list of all sighting objects from the database
	 * @throws SQLException
	 */
	public ArrayList <Sighting> selectAllSightings () throws SQLException {
		
		ArrayList <Sighting> sightings = new ArrayList<>();
		
		//Get a database connection
		try(Connection connection = getConnection(); PreparedStatement preparedStatement = connection.prepareStatement(constants.SELECT_ALL_SIGHTINGS);){
			
			//Execute query
			Logger.info(preparedStatement);
			ResultSet rs = preparedStatement.executeQuery();
            //Process the resulting set from the query
			while (rs.next()) {
				String nearestTown = rs.getString(constants.PLACE);
				String sightedBy = rs.getString(constants.PERSON);
				//Cast data to appropriate types
            	Sighting.Status currentStatus = Status.valueOf(rs.getString(constants.STATUS).toUpperCase());
            	int size = rs.getInt(constants.SIZE);
            	String time = rs.getTime(constants.TIME).toString();
            	String date = rs.getDate(constants.DATE).toString();
            	
            	sightings.add(new Sighting(nearestTown, sightedBy, currentStatus, size, time, date));
			} 
		}catch (SQLException e) {
  			//Log and re-throw the error
  			Logger.error("SightingService.selectAllSightings: Failed to search to pull all sightings");
  			throw e;
		}
			
		return sightings;
	}

	
}