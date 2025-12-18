package simple.controller;

import javax.naming.NamingException;
import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import simple.model.*;
import java.time.*;
import java.time.format.DateTimeParseException;

import org.owasp.html.HtmlPolicyBuilder;
import org.owasp.html.PolicyFactory;

import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.tinylog.Logger;

import simple.constants.*;
import simple.service.*;

/**
 * A single controller servlet to control the state of the web app.
 * @author ltanner
 */
public class ControllerServlet extends HttpServlet {
	
	private static final long serialVersionUID = 1L;
	
	//Create policy for sanitizing data input
	private static final PolicyFactory POLICY = new HtmlPolicyBuilder().toFactory();
	
	private static SightingService sightingService;
	
	//Initialize the web app by creating a static sighting service.
	public void init () {
		try {
		sightingService = new SightingService();
		} catch (NamingException e) {
			Logger.error(e.getLocalizedMessage());
		}
	}
	
	@Override
	/**
	 * Controls the method by which the servlet retrieves data from the sighting service.
	 * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		
		Logger.info("doGet Method for the ControllerServlet");
		String op = sanitize(request.getParameter(constants.OPERATION_PARAM));
		//Try block for different doPost functionalities 
		try {
			if(op == null || op.isEmpty()) {
				loadHomePage(request,response);
				return;
			}
			switch (op) {
				case "search":
					searchSightings(request,response);
					break;
				case "edit":
					loadEditPage(request,response);
					break;
				default:
					loadHomePage(request, response);
					break;
			}
		} catch (SQLException e) {
			Logger.error("SQLException caught at ControllerServlet.doGet: {}", e);
		}
       	 
        
	}
	
	
	@Override
	/**
	 * Controls the method by which the servlet posts queries to the sighting service.
	 * @see HttpServlet#doPost(HttpServletRequest request, HttpServletResponse response)
	 */
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
    throws ServletException, IOException {
		
		Logger.info("doPost Method for the ControllerServlet");
		String op = sanitize(request.getParameter(constants.OPERATION_PARAM));
		//Try block for different doPost functionalities 
        try {
        	if (op == null || op.isEmpty()) {
        		return;
        	}
        	switch (op) {
        		case "update":
        			updateSighting(request, response);
        			break;
        		case "delete":
        			deleteSighting(request, response);
        			break;
            	default:
            		insertSighting(request, response);
        			break;
        	}
  
        } catch (SQLException e) {
			Logger.error("SQLException caught at ControllerServlet.doPost: {}", e);
        }
    }
    
	/**
	 * Fetches sighting parameters from insert.jsp to create a new sighting instance and 
	 * forwards this sighting to SightingService.insertSighting().
	 * @param request
	 * @param response
	 * @throws SQLException
	 * @throws IOException
	 * @throws ServletException
	 * 
	 */
    private void insertSighting(HttpServletRequest request, HttpServletResponse response)
    throws SQLException, IOException, ServletException {
    	
    	//Get a dispatcher for the insert page
    	RequestDispatcher dispatcher = request.getRequestDispatcher(constants.INSERT);

    	//Get parameters from jsp page and sanitize them
        String nearestTown = sanitize(request.getParameter(constants.PLACE));
        String sightedBy = sanitize(request.getParameter(constants.PERSON));
        String statusString = sanitize(request.getParameter(constants.STATUS));
        Sighting.Status currentStatus;
        String sizeString = sanitize(request.getParameter(constants.SIZE));
        
        //Ensure no parameters are left empty
        if (isNullOrEmpty(nearestTown) || isNullOrEmpty(sightedBy) || isNullOrEmpty(statusString) || isNullOrEmpty(sizeString)) {
        	request.setAttribute("formSubmittedInsert", true);
            request.setAttribute("errorMessageInsert", "All fields must be filled out.");
            request.setAttribute("sightings", sightingService.selectAllSightings());
            dispatcher.forward(request, response);
        	return;
        }
        
        int size;
        //Cast size to an integer from string
        try {
        	size = Integer.parseInt(sizeString);
        } catch (NumberFormatException e) {
        	request.setAttribute("formSubmittedInsert", true);
            request.setAttribute("errorMessageInsert", "Size must be a valid number.");
            request.setAttribute("sightings", sightingService.selectAllSightings());
            dispatcher.forward(request, response);
            return;
        }
        
        //Cast status to ENUM type
        if (statusString.equals("burning") ) {
        	currentStatus = Sighting.Status.BURNING;
        } else if (statusString.equals("smoky")) {
        	currentStatus = Sighting.Status.SMOKY;
        } else {
        	currentStatus = Sighting.Status.NONACTIVE;
        }
        
        //Get the current date and time for the new sighting
        LocalDate date = LocalDate.now();
		LocalTime time = LocalTime.now();
		
		//Cast time and date to a string
		String dateString = date.toString();
		String timeString = time.toString().substring(0, 8);
		
		try {
			//Create the new sighting and send it to SightingService
			Sighting newSighting = new Sighting(nearestTown, sightedBy, currentStatus, size, timeString, dateString);
			sightingService.insertSighting(newSighting);
			response.sendRedirect(constants.CONTROLLER);   
		} catch (SQLException e) {
			//send user to error page
			Logger.error(e);
			dispatcher = request.getRequestDispatcher(constants.ERROR);
    		request.setAttribute(constants.ERROR_MESSAGE, e.getMessage() + " ");
    		request.setAttribute(constants.ERROR_LOCATION, "insertSighting query failed (service). Called by insertSighting (servlet)");
            response.sendRedirect(constants.ERROR);   
		} 
    }
    
    /**
     * Fetches a name from search.jsp. Makes use of SightingService.selectByPerson()
     * to return a list of matching sightings and its size to search.jsp. 
     * @param request
     * @param response
     * @throws SQLException
     * @throws IOException
     * @throws ServletException
     * 
     */
    private void searchSightings(HttpServletRequest request, HttpServletResponse response)
    	    throws SQLException, IOException, ServletException {
    	
    	//Get the person to search for and sanitize the input
    	String sightedBy = sanitize(request.getParameter(constants.PERSON));
    	Logger.info("Searching for: {}",sightedBy);
    	//Get a dispatcher for the search page
    	RequestDispatcher dispatcher;
    	//Ensure the person is not an empty string
        if (isNullOrEmpty(sightedBy)) {
    		dispatcher = request.getRequestDispatcher(constants.SEARCH);
        	request.setAttribute("formSubmittedSearch", true);
            request.setAttribute("errorMessageSearch", "Name cannot be blank.");
            request.setAttribute("sightings", sightingService.selectAllSightings());
            dispatcher.forward(request, response);
        	return;
        }
    	try {
    		dispatcher = request.getRequestDispatcher(constants.SEARCH);
    		//Create a list of sightings by the searched person
    		ArrayList <Sighting> searchedSightings = sightingService.selectByPerson(sightedBy);
    		//Get the list size
    		int searchResultSize = searchedSightings.size();
    		//If there are results from the search
    		if (searchResultSize > 0) {
    			//Display the results along with the size of the result set
    			String searchResultsSizeString = String.valueOf(searchedSightings.size());
    			String resultSizeMessage = "Your search matched "  + searchResultsSizeString + " sightings from our records: ";
    			request.setAttribute("searchResultsSize", resultSizeMessage);
    			request.setAttribute("searchedSightings", searchedSightings);
    		} else {
    			//Send no results message to user
    			String zeroResultsMessage = "Your search returned no results. Please ensure your query is exact.";
    			request.setAttribute("searchResultsEmpty", zeroResultsMessage);
    		}
    	} catch (SQLException e) {
			//send user to error page
			Logger.error(e);
			dispatcher = request.getRequestDispatcher(constants.ERROR);
    		request.setAttribute(constants.ERROR_MESSAGE, e.getMessage() + " ");
    		request.setAttribute(constants.ERROR_LOCATION, "selectByPerson query failed. Called by searchSightings");
            response.sendRedirect(constants.ERROR);   
    	}

    	dispatcher.forward(request, response);
    		
    }
    
    /**
     * Fetches a name, time, date and new town name from edit.jsp then formats and
     * forwards the information to SightingService.updateSighting().
     * @param request
     * @param response
     * @throws SQLException
     * @throws IOException
     * @throws ServletException
     * 
     */
    private void updateSighting (HttpServletRequest request, HttpServletResponse response)
    	    throws SQLException, IOException, ServletException {
    	
    	//Get parameters from jsp page and sanitize them
    	String nearestTown = sanitize(request.getParameter(constants.PLACE));
    	String sightedBy = sanitize(request.getParameter(constants.PERSON));
    	String time = sanitize(request.getParameter(constants.TIME));
    	String date = sanitize(request.getParameter(constants.DATE));
    	ArrayList<Sighting> allSightings;
    	//Get a dispatcher for the edit page
		RequestDispatcher dispatcher = request.getRequestDispatcher(constants.EDIT);

        //Ensure no parameters are left empty
        if (isNullOrEmpty(nearestTown) || isNullOrEmpty(sightedBy) || isNullOrEmpty(time) || isNullOrEmpty(date)) {
        	request.setAttribute("formSubmittedUpdate", true);
            request.setAttribute("errorMessageUpdate", "All fields must be filled out.");
            dispatcher.forward(request, response);
        	return;
        } else { 
    		try {POLICY
    			//Ensure proper date and time format through parsing
    			LocalTime parsedTime = LocalTime.parse(time);
    			LocalDate parsedDate = LocalDate.parse(date);
    			java.sql.Time sqlTime = java.sql.Time.valueOf(parsedTime);
    			java.sql.Date sqlDate = java.sql.Date.valueOf(parsedDate);
    			
    			//Update query through SightingService
    			sightingService.updateSighting(nearestTown, sightedBy, sqlTime, sqlDate);
    			//Ensure the change propagates to the list of all sightings
    			allSightings = sightingService.selectAllSightings();
    	    	request.setAttribute("sightings", allSightings);
    		} catch (DateTimeParseException e) {
    			//Send error message to user
    			request.setAttribute("formSubmittedUpdate", true);
    			request.setAttribute("errorMessageUpdate", "Time must be in format HH:mm:ss");
    			Logger.error("invalid time or date format: time = {}, date = {}", time, date);
    			//Ensure the list of all sightings does not disappear
    			allSightings = sightingService.selectAllSightings();
    	    	request.setAttribute("sightings", allSightings);
    		} catch (SQLException e) {
    			//send user to error page
    			Logger.error(e);
    			dispatcher = request.getRequestDispatcher(constants.ERROR);
        		request.setAttribute(constants.ERROR_MESSAGE, e.getMessage() + " ");
        		request.setAttribute(constants.ERROR_LOCATION, "updateSighting (service) query failed. Called by updateSighting (servlet)");
                response.sendRedirect(constants.ERROR);    		    		
    		}

    	}
    	dispatcher.forward(request, response);
    }
    
    /**
     * Fetches a name, time and date from edit.jsp then formats and forwards
     * the information to SightingService.deleteSighting().
     * @param request
     * @param response
     * @throws SQLException
     * @throws IOException
     * @throws ServletException
     */
    private void deleteSighting (HttpServletRequest request, HttpServletResponse response)
    	    throws SQLException, IOException, ServletException {
    	
    	//Get parameters from jsp page and sanitize them
    	String sightedBy = sanitize(request.getParameter(constants.PERSON));
    	String time = sanitize(request.getParameter(constants.TIME));
    	String date = sanitize(request.getParameter(constants.DATE));
		ArrayList<Sighting> allSightings = sightingService.selectAllSightings();
    	request.setAttribute("sightings", allSightings);
    	//Get a dispatcher for the edit page
		RequestDispatcher dispatcher = request.getRequestDispatcher(constants.EDIT);

        //Ensure no parameters are left empty
    	if (isNullOrEmpty(sightedBy) || isNullOrEmpty(time) || isNullOrEmpty(date)) {
        	request.setAttribute("formSubmittedDelete", true);
            request.setAttribute("errorMessageDelete", "All fields must be filled out.");
            dispatcher.forward(request, response);
        	return;
        }else {
    		try {
    			//Ensure proper date and time format through parsing
    			LocalTime parsedTime = LocalTime.parse(time);
    			LocalDate parsedDate = LocalDate.parse(date);
    			java.sql.Time sqlTime = java.sql.Time.valueOf(parsedTime);
    			java.sql.Date sqlDate = java.sql.Date.valueOf(parsedDate);
    			
    			//Delete query through SightingService
    			sightingService.deleteSighting(sightedBy, sqlTime, sqlDate);
    			//Ensure the change propagates to the list of all sightings
    			allSightings = sightingService.selectAllSightings();
    	    	request.setAttribute("sightings", allSightings);
    		} catch (DateTimeParseException e) {
    			//Send error message to user
    			Logger.error("Date time parse exception from delete sighting");
    			request.setAttribute("formSubmittedDelete", true);
    			request.setAttribute("errorMessageDelete", "Time must be in format HH:mm:ss");
    			Logger.error("invalid time or date format: time = {}, date = {}", time, date);
    			//Ensure the list of all sightings does not disappear
    			allSightings = sightingService.selectAllSightings();
    	    	request.setAttribute("sightings", allSightings);
    		} catch (SQLException e) {
    			Logger.error("SQL Exception exception from delete sighting");
    			//Send user to error page
    			Logger.error(e);
    			dispatcher = request.getRequestDispatcher(constants.ERROR);
        		request.setAttribute(constants.ERROR_MESSAGE, e.getMessage() + " ");
        		request.setAttribute(constants.ERROR_LOCATION, "deleteSighting (service) query failed. Called by deletSighting (servlet)");
                response.sendRedirect(constants.ERROR);    		
                }
    	}

    	dispatcher.forward(request, response);
    }
    
    /**
     * Uses SightingService.selectAllSightings() to load a list of all
     * sightings to the home page.
     * @param request
     * @param response
     * @throws SQLException
     * @throws IOException
     * @throws ServletException
     */
    private void loadHomePage (HttpServletRequest request, HttpServletResponse response)
    	    throws SQLException, IOException, ServletException {
    	 
    	RequestDispatcher dispatcher;
    	try {
    		dispatcher = request.getRequestDispatcher(constants.HOME);
    		//Select the entire table
    		ArrayList<Sighting> sightings = sightingService.selectAllSightings();
    		request.setAttribute("sightings", sightings);
    	} catch (SQLException e) {
			//Send user to error page
			Logger.error(e);
    		dispatcher = request.getRequestDispatcher(constants.ERROR);
    		request.setAttribute(constants.ERROR_MESSAGE, e.getMessage() + " ");
    		request.setAttribute(constants.ERROR_LOCATION, "selectAllSightings query failed. Called by loadHomePage");
            response.sendRedirect(constants.ERROR);
    	}
    	//Send list or error to the home jsp page
        dispatcher.forward(request, response);
    }
    
    /**
     * Uses SightingService.selectAllSightings() to load a list of all
     * sightings to the edit page.
     * @param request
     * @param response
     * @throws SQLException
     * @throws IOException
     * @throws ServletException
     * 
     */
    private void loadEditPage(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, IOException, ServletException {
    	//Follow the same process as listAllSightings for edit jsp page 
    	RequestDispatcher dispatcher;
    	try {
    		dispatcher = request.getRequestDispatcher(constants.EDIT);
    		//Select the entire table
    		ArrayList<Sighting> sightings = sightingService.selectAllSightings();
    		request.setAttribute("sightings", sightings);
    	} catch (SQLException e) {
			//Send user to error page
			Logger.error(e);
    		dispatcher = request.getRequestDispatcher(constants.ERROR);
    		request.setAttribute(constants.ERROR_MESSAGE, e.getMessage() + " ");
    		request.setAttribute(constants.ERROR_LOCATION, "selectAllSightings query failed. Called by loadEditPage");
            response.sendRedirect(constants.ERROR);
    	}
    	//Send list or error to the home jsp page
        dispatcher.forward(request, response);
    }
    
    /**
     * 
     * @param input
     * @return sanitized output string
     */
    private String sanitize (String input) {
    	//return a string sanitized of malicious input
    	return POLICY.sanitize(input);
    }
    /**
     * 
     * @param s
     * @return True if s is null, empty or purely whitespace. False otherwise.
     */
    private boolean isNullOrEmpty (String s) {
    	//Check if the string is null, empty or purely whitespace
    	return s == null || s.trim().isEmpty();
    }

}

