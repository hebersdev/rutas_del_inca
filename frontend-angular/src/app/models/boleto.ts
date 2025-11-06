export interface Boleto {
  id_Boleto: number;
  usuario: any;
  lugar: any;
  cantidadAdultos: number;
  cantidadNinos: number;
  fechaBoleto: string;
  idiomaTour : string;
  total?: number;
  estadoPago?: string;
  nombreCliente?: string;
  correoCliente?: string;
  personas?: {
    nombres: string;
    apellidos: string;
    dia: number;
    mes: number;
    anio: number;
  }[];
  
}