import { Component } from '@angular/core';
import { Usuario } from '../../../../models/usuario';
import { UsuarioResponse } from '../../../../models/usuarioResponse';
import { UsuariosService } from '../../../../core/services/usuarios.service';
import { ActivatedRoute, Router } from '@angular/router';
import { Role } from '../../../../models/role';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';

@Component({
  selector: 'app-consulta-usuario',
  imports: [CommonModule, FormsModule],
  templateUrl: './consulta-usuario.component.html',
  styleUrl: './consulta-usuario.component.css'
})
export class ConsultaUsuarioComponent {
  usuarios: Usuario[] = [];
  usuariosFiltrados: Usuario[] = [];
  cargando: boolean = false;    
  filtroBusqueda: string = '';
  filtroRol: string = '';

  constructor(
    private usuarioService: UsuariosService,
    private router: Router,
    private route: ActivatedRoute
  ) { }

  ngOnInit(): void {
    this.cargarUsuarios();
  }

  cargarUsuarios(): void {
    this.cargando = true;
    this.usuarioService.listarUsuarios().subscribe({
      next: (response: UsuarioResponse) => {
        this.usuarios = response.usuarios;
        this.usuariosFiltrados = [...this.usuarios];
        this.cargando = false;
      },
      error: (error) => {
        this.cargando = false;
      }
    });
  }

  aplicarFiltros(): void {
    let filtered = [...this.usuarios];

    if (this.filtroBusqueda) {
      const searchTerm = this.filtroBusqueda.toLowerCase();
      filtered = filtered.filter(usuario =>
        usuario.email.toLowerCase().includes(searchTerm) ||
        usuario.nombre.toLowerCase().includes(searchTerm)
      );
    }

    if (this.filtroRol) {
      filtered = filtered.filter(usuario =>
        usuario.roles.some((role: Role) => role.name === this.filtroRol)
      );
    }

    this.usuariosFiltrados = filtered;
  }

  onFiltroChange(): void {
    this.aplicarFiltros();
  }

  limpiarFiltros(): void {
    this.filtroBusqueda = '';
    this.filtroRol = '';
    this.aplicarFiltros();
  }

  editarUsuario(usuario: Usuario): void {
    this.router.navigate(['/administracion/registroUsuario', usuario.idUsuario]);
  }

  eliminarUsuario(id: number): void {
  if (!id || id <= 0) {
    return;
  }

    this.cargando = true;
    this.usuarioService.eliminarUsuario(id).subscribe({
      next: () => {
        this.cargarUsuarios();
        this.cargando = false;
      },
      error: () => {
        this.cargando = false;
      }
    });
}

  getRolDisplayName(roleName: string): string {
    switch(roleName) {
      case 'ROLE_ADMIN':
        return 'Administrador';
      case 'ROLE_TRABAJADOR':
        return 'Trabajador';
      case 'ROLE_USUARIO':
      default:
        return 'Usuario';
    }
  }

  contarAdministradores(): number {
    return this.usuariosFiltrados.filter(u => 
      u.roles.some((role: Role) => role.name === 'ROLE_ADMIN')
    ).length;
  }

  contarTrabajadores(): number {
    return this.usuariosFiltrados.filter(u => 
      u.roles.some((role: Role) => role.name === 'ROLE_TRABAJADOR')
    ).length;
  }

  contarUsuarios(): number {
    return this.usuariosFiltrados.filter(u => 
      u.roles.some((role: Role) => role.name === 'ROLE_USUARIO')
    ).length;
  }
}