package simple.controller;

import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;
import java.util.ArrayList;


import org.tinylog.Logger;

import static org.junit.jupiter.api.Assertions.assertTrue;

import static org.mockito.Mockito.atLeast;

import static org.mockito.Mockito.mock;

import static org.mockito.Mockito.verify;

import static org.mockito.Mockito.when;

import static org.mockito.Mockito.eq;


import java.io.IOException;

import java.io.PrintWriter;

import java.io.StringWriter;


import javax.servlet.http.HttpServletResponse;

import javax.servlet.ServletException;

import javax.servlet.http.HttpServletRequest;

import javax.servlet.RequestDispatcher;



import org.junit.jupiter.api.Test;


import simple.service.*;

import simple.model.*;
import simple.constants.*;


public class ControllerServletTest {	


	/**

	 * An example of testing the Servlet

	 * @throws ServletException

	 * @throws IOException

	 */

	@Test
    void doGetTestWithNoOpParam() throws ServletException, IOException {

        
		HttpServletRequest request = mock(HttpServletRequest.class);       

        HttpServletResponse response = mock(HttpServletResponse.class);  
        
        RequestDispatcher dispatcher = mock(RequestDispatcher.class);

        when(request.getParameter(constants.OPERATION_PARAM)).thenReturn(null);

        when(request.getRequestDispatcher("home.jsp")).thenReturn(dispatcher);
        
        ControllerServlet servlet = new ControllerServlet();
        servlet.init();
        
        servlet.doGet(request, response);

        verify(dispatcher).forward(request, response);
        Logger.info("ControllerServlet test passed.");

        

    }
	
	@Test
	void doGetWithSearchOperation() throws ServletException, IOException, SQLException, NoSuchFieldException, SecurityException, IllegalArgumentException, IllegalAccessException {
		
		HttpServletRequest request = mock(HttpServletRequest.class);       

        HttpServletResponse response = mock(HttpServletResponse.class);  
        
        RequestDispatcher dispatcher = mock(RequestDispatcher.class);
        
        when(request.getParameter(constants.OPERATION_PARAM)).thenReturn("search");
        when(request.getParameter("Person")).thenReturn("Liam Tanner");
        when(request.getRequestDispatcher("search.jsp")).thenReturn(dispatcher);
        
        SightingService mockService = mock(SightingService.class);
        Sighting s = new Sighting("Town", "Liam Tanner", Sighting.Status.BURNING, 10, "09:45:13", "2025-06-13");
        ArrayList<Sighting> fakeResults = new ArrayList <> ();
        fakeResults.add(s);
        when(mockService.selectByPerson("Liam Tanner")).thenReturn(fakeResults);
        when(mockService.selectAllSightings()).thenReturn(fakeResults);
        
        ControllerServlet servlet = new ControllerServlet();
        servlet.init();
        
        java.lang.reflect.Field field = servlet.getClass().getDeclaredField("sightingService");
        field.setAccessible(true);
        field.set(servlet, mockService);
        
        servlet.doGet(request, response);
        
        verify(dispatcher).forward(request, response);
        verify(request).setAttribute(eq("searchedSightings"), eq(fakeResults));
        
        
	}


}