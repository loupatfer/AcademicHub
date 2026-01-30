package pt.ipleiria.estg.dei.ei.dae.academics.exceptions.mappers;

import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import pt.ipleiria.estg.dei.ei.dae.academics.exceptions.AlreadyInDesiredStateException;

import java.util.logging.Logger;

@Provider
public class AlreadyInDesiredStateExceptionMapper
    implements ExceptionMapper<AlreadyInDesiredStateException>
{
    private static final Logger logger =
        Logger.getLogger(AlreadyInDesiredStateException.class.getCanonicalName());

    @Override
    public Response toResponse(AlreadyInDesiredStateException e) {
        String errorMsg = e.getMessage();
        logger.warning("ERROR: " + errorMsg);
        return Response.status(Response.Status.CONFLICT)
                .entity(errorMsg)
                .build();
    }

}

