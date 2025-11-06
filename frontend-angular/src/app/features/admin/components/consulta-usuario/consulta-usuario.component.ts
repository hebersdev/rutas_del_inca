import { Component } from '@angular/core';
import { Usuario } from '../../../../models/usuario';
import { UsuarioResponse } from '../../../../models/usuarioResponse';
import { UsuariosService } from '../../../../core/services/usuarios.service';
import { Router } from '@angular/router';
import { Role } from '../../../../models/role';
import { CommonModule, NgClass } from '@angular/common';
import { FormsModule, NgModel, ReactiveFormsModule } from '@angular/forms';

@Component({
  selector: 'app-consulta-usuario',
  imports: [CommonModule, FormsModule, ReactiveFormsModule],
  templateUrl: './consulta-usuario.component.html',
  styleUrl: './consulta-usuario.component.css'
})
export class ConsultaUsuarioComponent {
  usuarios: Usuario[] = [];
  usuariosFiltrados: Usuario[] = [];
  cargando: boolean = false;
  
  filtroBusqueda: string = '';
  filtroRol: string = '';

  rolesDisponibles: string[] = ['ROLE_ADMIN', 'ROLE_TRABAJADOR', 'ROLE_USUARIO'];

  constructor(
    private usuarioService: UsuariosService,
    private router: Router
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
        console.error('Error al cargar usuarios:', error);
        this.cargando = false;
      }
    });
  }

  aplicarFiltros(): void {
    let filtered = [...this.usuarios];

    if (this.filtroBusqueda) {
      const searchTerm = this.filtroBusqueda.toLowerCase();
      filtered = filtered.filter(usuario =>
        usuario.username.toLowerCase().includes(searchTerm) ||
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
    this.router.navigate(['/administracion/registroUsuario', usuario.id_usuario]);
  }

  eliminarUsuario(id: number): void {
    if (confirm('¿Está seguro de que desea eliminar este usuario?')) {
      this.cargando = true;
      this.usuarioService.eliminarUsuario(id).subscribe({
        next: () => {
          this.cargarUsuarios();
        },
        error: (error) => {
          console.error('Error al eliminar usuario:', error);
          this.cargando = false;
        }
      });
    }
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

  getBadgeClass(roleName: string): string {
    switch(roleName) {
      case 'ROLE_ADMIN':
        return 'bg-danger';
      case 'ROLE_TRABAJADOR':
        return 'bg-warning text-dark';
      case 'ROLE_USUARIO':
      default:
        return 'bg-primary';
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

  contarTotal(): number {
    return this.usuariosFiltrados.length;
  }

  getRolesTexto(usuario: Usuario): string {
    return usuario.roles.map((role: Role) => this.getRolDisplayName(role.name)).join(', ');
  }

  getRolPrincipal(usuario: Usuario): string {
    const roles = usuario.roles.map((role: Role) => role.name);
    if (roles.includes('ROLE_ADMIN')) return 'Administrador';
    if (roles.includes('ROLE_TRABAJADOR')) return 'Trabajador';
    return 'Usuario';
  }

  getRolPrincipalClass(usuario: Usuario): string {
    const roles = usuario.roles.map((role: Role) => role.name);
    if (roles.includes('ROLE_ADMIN')) return 'text-danger';
    if (roles.includes('ROLE_TRABAJADOR')) return 'text-warning';
    return 'text-primary';
  }
}