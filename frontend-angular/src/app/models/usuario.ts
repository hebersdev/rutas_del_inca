import { Role } from "./role";

export interface Usuario {
  id_usuario?: number;   
  username: string;
  nombre: string;
  email: string;
  password?: string;     
  roles: Role[];
}