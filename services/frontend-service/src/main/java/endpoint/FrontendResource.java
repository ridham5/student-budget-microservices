package endpoint;

import helper.UserSession;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.SecurityContext;

/**
 * The frontend no longer checks passwords itself: users log in through User
 * Management, and this endpoint just reports who the login token belongs to.
 */
@Path("/frontend")
public class FrontendResource {
    @GET
    @Path("/session")
    @Produces(MediaType.APPLICATION_JSON)
    public UserSession session(@Context SecurityContext security) {
        return new UserSession(security.getUserPrincipal().getName(), true);
    }
}
