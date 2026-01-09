import { ComponentFixture, TestBed } from '@angular/core/testing';

import { ObservationsStations } from './observations-stations';

describe('ObservationsStations', () => {
  let component: ObservationsStations;
  let fixture: ComponentFixture<ObservationsStations>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ObservationsStations]
    })
    .compileComponents();

    fixture = TestBed.createComponent(ObservationsStations);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
