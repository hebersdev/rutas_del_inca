export interface Lugares {
    id_lugar: number;
    nombre: string;
    descripcion: string;
    guia?: string;
    direccion: string;
    categoriaLugar: string[];
    nivelLugar: string;
    descuento?: number;
    precio: number;
    duracionTour: number;
    idiomasTour: string[];
    imagenUrl: string;
}
