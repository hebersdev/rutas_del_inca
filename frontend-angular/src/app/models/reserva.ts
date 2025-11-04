export interface Reserva {
  id_reserva: number;
  usuario: any;
  lugar: any;
  cantidadAdultos: number;
  cantidadNinos: number;
  fechaReserva: string;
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