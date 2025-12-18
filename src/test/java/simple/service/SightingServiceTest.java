package simple.service;

import org.tinylog.Logger;
import static org.junit.jupiter.api.Assertions.*;

import static org.mockito.Mockito.atLeast;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.*;

import org.nfis.db.*;

import java.time.*;
import java.sql.Date;
import java.sql.Time;
import java.sql.ResultSet;
import java.sql.PreparedStatement;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import javax.naming.NamingException;

import simple.constants.*;
import simple.model.*;



public class SightingServiceTest {
	
    private Connection conn;
    private SightingService service;
    
    @BeforeEach
    public void setUp() throws SQLException, NamingException {
        TomcatConnectionManager mockManager = mock(TomcatConnectionManager.class);
        conn = mock(Connection.class);
        when(mockManager.getConnection()).thenReturn(conn);
        service = new SightingService(mockManager);
    }
    @Test
    public void getConnectionTest() {
    	Logger.info("Testing getConnection");
    	try {
    		assertNotNull(service.getConnection());
        	when(conn.isClosed()).thenReturn(false, true);
        	assertFalse(conn.isClosed(), "Connection should not be closed");
        	conn.close();
        	assertTrue(conn.isClosed(), "Connection should be closed");
        	Logger.info("Test passed");
    	} catch (SQLException e) {
    		fail("Connection test failed" + e.getMessage());
    	}
    }

	@Test
	public void insertSightingTest() {
	    Logger.info("Testing insertSighting");
	    // Mock JDBC components
	    PreparedStatement mockStmt = mock(PreparedStatement.class);
	    ResultSet mockRs = mock(ResultSet.class);
	    try {
	    	// Set up the connection to return the mock prepared statement
	    	when(conn.prepareStatement(constants.INSERT_SIGHTING_SQL)).thenReturn(mockStmt);
	    	when(conn.prepareStatement(constants.SELECT_ALL_SIGHTINGS)).thenReturn(mockStmt);
	    	when(mockStmt.executeQuery()).thenReturn(mockRs);
	    	// Configure the result set to simulate one result row
	    	when(mockRs.next()).thenReturn(true).thenReturn(false); // one row, then done
	    	when(mockRs.getString(constants.PLACE)).thenReturn("Ladysmith");
	    	when(mockRs.getString(constants.PERSON)).thenReturn("Liam Tanner");
	    	when(mockRs.getString(constants.STATUS)).thenReturn("burning");
	    	when(mockRs.getInt(constants.SIZE)).thenReturn(1);
	    	when(mockRs.getTime(constants.TIME)).thenReturn(Time.valueOf("12:00:00"));
	    	when(mockRs.getDate(constants.DATE)).thenReturn(Date.valueOf("2025-06-18"));
	    	// Create test sighting
	    	Sighting sighting = new Sighting("Ladysmith", "Liam Tanner", Sighting.Status.BURNING, 1, "12:00:00", "2025-06-18");
	    	// Run insert
	    	service.insertSighting(sighting);
	    	// Call selectAllSightings to retrieve the mocked result
	    	ArrayList<Sighting> result = service.selectAllSightings();
	    	// Assert
	    	assertEquals(1, result.size());
	    	assertEquals(sighting, result.get(0));
	    } catch (SQLException e) {
    		fail("Insert test failed to get connection" + e.getMessage());
	    }
	}
	
	@Test 
	public void selectAllSightingsTest() throws SQLException {
	    Logger.info("Testing selectAllSightings");
		// Mocks
	    PreparedStatement mockStmt = mock(PreparedStatement.class);
	    ResultSet mockRs = mock(ResultSet.class);
	    try {
	    	// When connection prepares a statement, return mock statement
	    	when(conn.prepareStatement(constants.SELECT_ALL_SIGHTINGS)).thenReturn(mockStmt);
	    	// When statement executes query, return mock result set
	    	when(mockStmt.executeQuery()).thenReturn(mockRs);
	    	// Simulate two rows, then end
	    	when(mockRs.next()).thenReturn(true, true, false);
	    
	    	when(mockRs.getString(constants.PLACE)).thenReturn("Victoria", "Nanaimo");
	    	when(mockRs.getString(constants.PERSON)).thenReturn("Alice", "Bob");
	    	when(mockRs.getString(constants.STATUS)).thenReturn("burning", "nonactive");
	    	when(mockRs.getInt(constants.SIZE)).thenReturn(10, 5);
	    	when(mockRs.getTime(constants.TIME)).thenReturn(Time.valueOf("10:00:00"), Time.valueOf("12:00:00"));
	    	when(mockRs.getDate(constants.DATE)).thenReturn(Date.valueOf("2025-06-18"), Date.valueOf("2025-06-17"));
	    	// Act
	    	ArrayList<Sighting> results = service.selectAllSightings();
	    	// Assert
	    	assertEquals(2, results.size());
	    	Sighting s1 = results.get(0);
	    	assertEquals("Victoria", s1.getNearestTown());
	    	assertEquals("Alice", s1.getSightedBy());
	    	assertEquals(Sighting.Status.BURNING, s1.getCurrentStatus());
	    	assertEquals(10, s1.getSize());
	    	assertEquals("10:00:00", s1.getTime());
	    	assertEquals("2025-06-18", s1.getDate());
	    	Sighting s2 = results.get(1);
	    	assertEquals("Nanaimo", s2.getNearestTown());
	    	assertEquals("Bob", s2.getSightedBy());
	    	assertEquals(Sighting.Status.NONACTIVE, s2.getCurrentStatus());
	    	assertEquals(5, s2.getSize());
	    	assertEquals("12:00:00", s2.getTime());
	    	assertEquals("2025-06-17", s2.getDate());
	    } catch (SQLException e) {
	    	fail("selectAllSightings test failed to get connection" + e.getMessage());
	    }

	}
	@Test
	public void selectByPersonTest () {
	    Logger.info("Testing selectByPerson");
		// Mocks
	    PreparedStatement mockStmt = mock(PreparedStatement.class);
	    ResultSet mockRs = mock(ResultSet.class);
	    try {
	    	 // Mock connection behavior
	        when(conn.prepareStatement(constants.SELECT_SIGHTING_BY_PERSON)).thenReturn(mockStmt);
	        when(mockStmt.executeQuery()).thenReturn(mockRs);
	        // Simulate two results from the query
	        when(mockRs.next()).thenReturn(true, true, false);
	        // Return values for each row
	        when(mockRs.getString(constants.PLACE)).thenReturn("Tofino", "Ucluelet");
	        when(mockRs.getString(constants.STATUS)).thenReturn("burning", "smoky");
	        when(mockRs.getInt(constants.SIZE)).thenReturn(100, 50);
	        when(mockRs.getTime(constants.TIME)).thenReturn(Time.valueOf("08:00:00"), Time.valueOf("09:15:00"));
	        when(mockRs.getDate(constants.DATE)).thenReturn(Date.valueOf("2025-06-18"), Date.valueOf("2025-06-19"));
	        // Act
	        ArrayList<Sighting> sightings = service.selectByPerson("Alice");
	        // Assert
	        assertEquals(2, sightings.size());
	        Sighting s1 = sightings.get(0);
	        assertEquals("Tofino", s1.getNearestTown());
	        assertEquals("Alice", s1.getSightedBy());
	        assertEquals(Sighting.Status.BURNING, s1.getCurrentStatus());
	        assertEquals(100, s1.getSize());
	        assertEquals("08:00:00", s1.getTime());
	        assertEquals("2025-06-18", s1.getDate());
	        Sighting s2 = sightings.get(1);
	        assertEquals("Ucluelet", s2.getNearestTown());
	        assertEquals("Alice", s2.getSightedBy()); 
	        assertEquals(Sighting.Status.SMOKY, s2.getCurrentStatus());
	        assertEquals(50, s2.getSize());
	        assertEquals("09:15:00", s2.getTime());
	        assertEquals("2025-06-19", s2.getDate());
	    } catch (SQLException e) {
	    	fail("selectByPerson test failed to get connection" + e.getMessage());
	    }
	}
	 
	@Test
	public void updateSightingTest() { 
	    Logger.info("Testing updateSighting");
	    PreparedStatement mockStmt = mock(PreparedStatement.class);
	    ResultSet mockRs = mock(ResultSet.class);
	    try {
	    	// When connection prepares a statement, return mock statement
	    	when(conn.prepareStatement(constants.UPDATE_SIGHTING_SQL)).thenReturn(mockStmt);
	    	when(conn.prepareStatement(constants.INSERT_SIGHTING_SQL)).thenReturn(mockStmt);
	    	when(conn.prepareStatement(constants.SELECT_SIGHTING_BY_PERSON)).thenReturn(mockStmt);
	    	// When statement executes query, return mock result set
	    	when(mockStmt.executeQuery()).thenReturn(mockRs);
	    	
	        when(mockRs.next()).thenReturn(true, false);
	        when(mockRs.getString(constants.PLACE)).thenReturn("Old Town");
	        when(mockRs.getString(constants.STATUS)).thenReturn("burning");
	        when(mockRs.getInt(constants.SIZE)).thenReturn(5);
	        when(mockRs.getTime(constants.TIME)).thenReturn(Time.valueOf("08:00:00"));
	        when(mockRs.getDate(constants.DATE)).thenReturn(Date.valueOf("2025-06-18"));
	        //Insert a test sighting
	        //Get the current date and time for the new sighting
	        LocalDate date = LocalDate.now();
			LocalTime time = LocalTime.now();
			
			java.sql.Time sqlTime = java.sql.Time.valueOf(time);
			java.sql.Date sqlDate = java.sql.Date.valueOf(date);
			//Cast time and date to a string
			String dateStr = sqlDate.toString();
			String timeStr = sqlTime.toString();
		
	        Sighting original = new Sighting("OldTown", "Update Test Person", Sighting.Status.BURNING, 5, timeStr, dateStr);
	        service.insertSighting(original);
	        //Call the update method to change the town
	        service.updateSighting("NewTown", "Update Test Person", sqlTime, sqlDate);
	        Logger.debug("Original Sighting time: {}, date: {}. Updated Sighting time: {}, date: {}",timeStr,dateStr,sqlTime,sqlDate);
	        // Step 3: Fetch sightings for that person and check that it updated
	        ArrayList<Sighting> results = service.selectByPerson("Update Test Person");
	        assertFalse(results.isEmpty(), "Expected at least one sighting");
	        Sighting updated = results.get(results.size() - 1);
	        Logger.debug("updated town name is: {}", updated.getNearestTown());
	        assertEquals("NewTown", updated.getNearestTown(), "Nearest town should be updated to 'NewTown'");
	    } catch (SQLException e) { 
	        fail("Update test failed: " + e.getMessage());
	    }
	}
	
	
}