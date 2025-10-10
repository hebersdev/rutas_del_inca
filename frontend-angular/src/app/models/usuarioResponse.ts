import { Role } from "./role";
import { Usuario } from "./usuario";

export interface UsuarioResponse {
    usuarios : Usuario[];
    roles: Role[];
}