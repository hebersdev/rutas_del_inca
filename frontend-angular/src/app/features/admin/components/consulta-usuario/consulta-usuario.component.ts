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
    return roleName === 'ROLE_ADMIN' ? 'Administrador' : 'Usuario';
  }

  getBadgeClass(roleName: string): string {
    return roleName === 'ROLE_ADMIN' ? 'bg-danger' : 'bg-primary';
  }

  contarAdministradores(): number {
    return this.usuariosFiltrados.filter(u => 
      u.roles.some((role: Role) => role.name === 'ROLE_ADMIN')
    ).length;
  }

  contarUsuarios(): number {
    return this.usuariosFiltrados.filter(u => 
      u.roles.some((role: Role) => role.name === 'ROLE_USUARIO')
    ).length;
  }

  getRolesTexto(usuario: Usuario): string {
    return usuario.roles.map((role: Role) => this.getRolDisplayName(role.name)).join(', ');
  }
}