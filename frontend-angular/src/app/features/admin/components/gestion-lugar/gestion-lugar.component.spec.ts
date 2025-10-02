import { ComponentFixture, TestBed } from '@angular/core/testing';

import { GestionLugarComponent } from './gestion-lugar.component';

describe('GestionLugarComponent', () => {
  let component: GestionLugarComponent;
  let fixture: ComponentFixture<GestionLugarComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [GestionLugarComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(GestionLugarComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
