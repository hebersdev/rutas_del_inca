import { Role } from "./role";

export interface Usuario {
  idUsuario?: number;   
  nombre: string;
  email: string;
  password?: string;     
  roles: Role[];
}