package endpoint;

import business.UserBusiness;
import helper.LoginResponse;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

@Path("/users")
public class UserResource {
    @POST
    @Path("/register")
    @Produces(MediaType.APPLICATION_JSON)
    public Response registerUser(@FormParam("email") String email, @FormParam("password") String password) {
        if (!UserBusiness.isValidRegistration(email, password)) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\":\"Enter a valid email and a password of at least "
                            + UserBusiness.MIN_PASSWORD_LENGTH + " characters\"}").build();
        }
        if (!UserBusiness.registerUser(email, password)) {
            return Response.status(Response.Status.CONFLICT).entity("{\"error\":\"Could not register (email may be taken)\"}").build();
        }
        return Response.status(Response.Status.CREATED).entity("true").build();
    }

    @POST
    @Path("/login")
    @Produces(MediaType.APPLICATION_JSON)
    public Response loginUser(@FormParam("email") String email, @FormParam("password") String password) {
        LoginResponse login = UserBusiness.loginUser(email, password);
        if (login == null) {
            // Same answer for "no such user" and "wrong password", so emails can't be probed.
            return Response.status(Response.Status.UNAUTHORIZED).entity("{\"error\":\"Invalid email or password\"}").build();
        }
        return Response.ok(login).build();
    }
}
