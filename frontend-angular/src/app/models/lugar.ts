import { CategoriaLugar } from "./categoriaLugar";
import { IdiomaTour } from "./idiomaTour";

export interface Lugar {
  id_lugar?: number;
  nombre: string;
  descripcion: string;
  guia: string;
  categoriaLugar: CategoriaLugar[];
  precio: number;
  duracionTour: number;
  idiomasTour: IdiomaTour[];
  imagenUrl?: string;
}

export interface CreateLugarRequest {
  nombre: string;
  descripcion: string;
  guia: string;
  categoriaLugar: CategoriaLugar[];
  precio: number;
  duracionTour: number;
  idiomasTour: IdiomaTour[];
  imagenUrl?: string;
}