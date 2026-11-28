package endpoint;

import business.BudgetBusiness;
import helper.Budget;
import helper.Tip;
import javax.ws.rs.*;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.SecurityContext;
import security.AuthFilter;
import java.util.List;

@Path("/budget")
public class BudgetResource {
    @POST
    @Path("/add")
    @Produces(MediaType.APPLICATION_JSON)
    public boolean addBudget(@FormParam("email") String email, @FormParam("category") String category, @FormParam("amount") double amount, @Context SecurityContext security) {
        AuthFilter.requireSelf(security, email); // only your own data
        return BudgetBusiness.addBudget(email, category, amount);
    }

    @GET
    @Path("/get/{email}")
    @Produces(MediaType.APPLICATION_JSON)
    public List<Budget> getBudgets(@PathParam("email") String email, @Context SecurityContext security) {
        AuthFilter.requireSelf(security, email); // only your own data
        return BudgetBusiness.getBudgets(email);
    }

    @GET
    @Path("/tips/{email}")
    @Produces(MediaType.APPLICATION_JSON)
    public List<Tip> getTips(@PathParam("email") String email, @Context SecurityContext security) {
        AuthFilter.requireSelf(security, email); // only your own data
        return BudgetBusiness.getTips(email);
    }
}
