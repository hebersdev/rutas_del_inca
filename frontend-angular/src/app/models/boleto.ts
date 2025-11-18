import { CategoriaLugar } from "./categoriaLugar";

export interface Boleto {
  id_Boleto: number;
  usuario: any;
  lugar: any;
  cantidadAdultos: number;
  cantidadNinos: number;
  fechaBoleto: string;
  idiomaTour : string;
  categoriaLugar : string;
  total?: number;
  estadoPago?: string;
  nombreCliente?: string;
  correoCliente?: string;
  
}