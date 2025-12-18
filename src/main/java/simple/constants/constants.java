package simple.constants;

public class constants{
	
	//Sql queries for prepared statements
    public static final String INSERT_SIGHTING_SQL = "INSERT INTO ltanner.sightings (nearestTown, sightedBy, currentStatus, size, time, date) VALUES " + " (?, ?, ?::status_new, ?, ?, ?);";
    public static final String SELECT_SIGHTING_BY_PERSON = "select * from ltanner.sightings where sightedBy = ?;";
    public static final String SELECT_ALL_SIGHTINGS = "select * from sightings";
    public static final String DELETE_SIGHTING_SQL = "delete from ltanner.sightings where sightedBy = ? and time = ? and date = ?;";
    public static final String UPDATE_SIGHTING_SQL = "update ltanner.sightings set nearestTown = ? where sightedBy = ? and time = ? and date = ?;";
    
    //Db access strings for Tomcat connection manager
    public static final String DB_RESOURCE = "jdbc/dbcp";
    public static final String NAMING_CONTEXT = "java:comp/env";
    
    //Sighting attribute strings
    public static final String PERSON = "sightedBy";
    public static final String PLACE = "nearestTown";
    public static final String STATUS = "currentStatus";
    public static final String SIZE = "size";
    public static final String TIME = "time";
    public static final String DATE = "date";
    
    //Servlet 
	public static final String OPERATION_PARAM = "operation";
	public static final String CONTROLLER = "ControllerServlet";
	public static final String ERROR_MESSAGE = "errorMessage";
	public static final String ERROR_LOCATION = "errorLocation";
	
	//Jsp Pages
	public static final String HOME = "home.jsp";
	public static final String INSERT = "insert.jsp";
	public static final String SEARCH = "search.jsp";
	public static final String EDIT = "edit.jsp";
	public static final String ERROR = "error.jsp";

	
	
}