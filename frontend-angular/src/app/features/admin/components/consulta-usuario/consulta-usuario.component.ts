import { Component, OnInit, ViewChild } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, ActivatedRoute } from '@angular/router';
import { TableModule, Table } from 'primeng/table';
import { ButtonModule } from 'primeng/button';
import { InputTextModule } from 'primeng/inputtext';
import { DropdownModule } from 'primeng/dropdown';
import { TagModule } from 'primeng/tag';
import { ToastModule } from 'primeng/toast';
import { ConfirmDialogModule } from 'primeng/confirmdialog';
import { ConfirmationService, MessageService } from 'primeng/api';
import { DialogModule } from 'primeng/dialog';
import { ToolbarModule } from 'primeng/toolbar';
import { IconFieldModule } from 'primeng/iconfield';
import { InputIconModule } from 'primeng/inputicon';
import { Usuario } from '../../../../models/usuario';
import { UsuarioResponse } from '../../../../models/usuarioResponse';
import { UsuariosService } from '../../../../core/services/usuarios.service';
import { Role } from '../../../../models/role';
import { ViewEncapsulation } from '@angular/core';


@Component({
  selector: 'app-consulta-usuario',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    TableModule,
    ButtonModule,
    InputTextModule,
    DropdownModule,
    TagModule,
    ToastModule,
    ConfirmDialogModule,
    DialogModule,
    ToolbarModule,
    IconFieldModule,
    InputIconModule
  ],
  providers: [MessageService, ConfirmationService],
  templateUrl: './consulta-usuario.component.html',
  styleUrls: ['./consulta-usuario.component.css'],
    encapsulation: ViewEncapsulation.None

})
export class ConsultaUsuarioComponent implements OnInit {
  @ViewChild('dt') tabla!: Table;

  usuarios: Usuario[] = [];
  cargando: boolean = false;
  filtroRol: string = '';
  terminoBusqueda: string = '';

  opcionesRoles = [
    { etiqueta: 'Todos los roles', valor: '' },
    { etiqueta: 'Administrador', valor: 'ROLE_ADMIN' },
    { etiqueta: 'Usuario', valor: 'ROLE_USUARIO' },
    { etiqueta: 'Trabajador', valor: 'ROLE_TRABAJADOR' }
  ];

  camposFiltroGlobal: string[] = ['email', 'nombre'];
  constructor(
    private usuarioService: UsuariosService,
    private router: Router,
    private route: ActivatedRoute,
    private servicioMensajes: MessageService,
    private servicioConfirmacion: ConfirmationService
  ) {}

  ngOnInit(): void {
    this.cargarUsuarios();
  }

  cargarUsuarios(): void {
    this.cargando = true;
    this.usuarioService.listarUsuarios().subscribe({
      next: (respuesta: UsuarioResponse) => {
        console.log('Usuarios cargados:', respuesta.usuarios);
        this.usuarios = respuesta.usuarios || [];
        this.cargando = false;
      },
      error: (error) => {
        console.error('Error al cargar usuarios:', error);
        this.cargando = false;
      }
    });
  }

  onBuscarChange(event: Event): void {
    const elemento = event.target as HTMLInputElement;
    const valor = elemento.value;
    this.terminoBusqueda = valor;
    this.tabla.filterGlobal(valor, 'contains');
  }

  aplicarFiltroRol(): void {
    if (this.filtroRol) {
      let usuariosFiltrados = this.usuarios.filter(usuario =>
        usuario.roles.some((rol: Role) => rol.name === this.filtroRol)
      );

      if (this.terminoBusqueda) {
        const termino = this.terminoBusqueda.toLowerCase();
        usuariosFiltrados = usuariosFiltrados.filter(usuario =>
          usuario.email.toLowerCase().includes(termino) ||
          usuario.nombre.toLowerCase().includes(termino)
        );
      }

      this.tabla.filteredValue = usuariosFiltrados;
    } else {
      if (this.terminoBusqueda) {
        this.tabla.filterGlobal(this.terminoBusqueda, 'contains');
      } else {
        this.tabla.filteredValue = null;
      }
    }
  }

  limpiarFiltros(): void {
    this.filtroRol = '';
    this.terminoBusqueda = '';
    if (this.tabla) {
      this.tabla.reset();
      const inputBusqueda = document.querySelector('.search-input') as HTMLInputElement;
      if (inputBusqueda) {
        inputBusqueda.value = '';
      }
    }
  }

  editarUsuario(usuario: Usuario): void {
    if (usuario.idUsuario) {
      this.router.navigate(['/administracion/registroUsuario', usuario.idUsuario]);
    } else {
    }
  }

  eliminarUsuario(usuario: Usuario): void {
    if (!usuario.idUsuario || usuario.idUsuario <= 0) {
      return;
    }

    this.servicioConfirmacion.confirm({
      message: `¿Estás seguro de que quieres eliminar al usuario ${usuario.nombre}?`,
      header: 'Confirmar eliminación',
      icon: 'pi pi-exclamation-triangle',
      acceptLabel: 'Sí',
      rejectLabel: 'No',
      accept: () => {
        this.cargando = true;
        this.usuarioService.eliminarUsuario(usuario.idUsuario!).subscribe({
          next: () => {
            this.cargarUsuarios();
            // Mensaje removido
          },
          error: (error) => {
            console.error('Error al eliminar usuario:', error);
            this.cargando = false;
            // Mensaje removido
          }
        });
      }
    });
  }

  obtenerNombreRol(nombreRol: string): string {
    switch(nombreRol) {
      case 'ROLE_ADMIN':
        return 'Administrador';
      case 'ROLE_TRABAJADOR':
        return 'Trabajador';
      case 'ROLE_USUARIO':
      default:
        return 'Usuario';
    }
  }

  obtenerSeveridadRol(nombreRol: string): string {
    switch(nombreRol) {
      case 'ROLE_ADMIN':
        return 'danger';
      case 'ROLE_TRABAJADOR':
        return 'warning';
      case 'ROLE_USUARIO':
      default:
        return 'info';
    }
  }

  obtenerUsuariosVisibles(): Usuario[] {
    return this.tabla?.filteredValue || this.usuarios;
  }

  contarAdministradores(): number {
    return this.obtenerUsuariosVisibles().filter(usuario => 
      usuario.roles.some((rol: Role) => rol.name === 'ROLE_ADMIN')
    ).length;
  }

  contarTrabajadores(): number {
    return this.obtenerUsuariosVisibles().filter(usuario => 
      usuario.roles.some((rol: Role) => rol.name === 'ROLE_TRABAJADOR')
    ).length;
  }

  contarUsuarios(): number {
    return this.obtenerUsuariosVisibles().filter(usuario => 
      usuario.roles.some((rol: Role) => rol.name === 'ROLE_USUARIO')
    ).length;
  }

  obtenerTotalUsuarios(): number {
    return this.obtenerUsuariosVisibles().length;
  }
}