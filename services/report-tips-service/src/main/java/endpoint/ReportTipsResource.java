package endpoint;

import business.ReportTipsBusiness;
import helper.ReportTip;
import javax.ws.rs.*;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.SecurityContext;
import security.AuthFilter;
import java.util.List;

@Path("/reports")
public class ReportTipsResource {
    @POST
    @Path("/add")
    @Produces(MediaType.APPLICATION_JSON)
    public boolean addReport(@FormParam("email") String email, @FormParam("reportText") String reportText, 
                             @FormParam("tip") String tip, @Context SecurityContext security) {
        AuthFilter.requireSelf(security, email); // only your own data
        return ReportTipsBusiness.addReport(email, reportText, tip);
    }

    @GET
    @Path("/get/{email}")
    @Produces(MediaType.APPLICATION_JSON)
    public List<ReportTip> getReports(@PathParam("email") String email, @Context SecurityContext security) {
        AuthFilter.requireSelf(security, email); // only your own data
        return ReportTipsBusiness.getReports(email);
    }
}
