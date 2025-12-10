package DB;

import Autosalon.Authorization;
import Autosalon.Role;

public interface ISQLAuthorization {
    Role getRole(Authorization obj);
}
