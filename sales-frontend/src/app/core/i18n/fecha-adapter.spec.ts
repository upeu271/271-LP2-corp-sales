import { TestBed } from '@angular/core/testing';
import { DateAdapter } from '@angular/material/core';
import { FechaAdapter, provideFechasEs } from './fecha-adapter';

describe('FechaAdapter', () => {
  let adapter: DateAdapter<Date>;

  beforeEach(() => {
    TestBed.configureTestingModule({ providers: provideFechasEs() });
    adapter = TestBed.inject(DateAdapter);
  });

  it('provideFechasEs reemplaza al NativeDateAdapter por FechaAdapter', () => {
    expect(adapter).toBeInstanceOf(FechaAdapter);
  });

  it('lee "1/11/2026" como 1 de noviembre (día/mes/año), no como 11 de enero', () => {
    const fecha = adapter.parse('1/11/2026', null)!;
    expect([fecha.getFullYear(), fecha.getMonth(), fecha.getDate()]).toEqual([2026, 10, 1]);
    expect(adapter.parse('30/11/2026', null)!.getDate()).toBe(30);
  });

  it('una fecha imposible es inválida (y el datepicker marca el error matDatepickerParse)', () => {
    expect(adapter.isValid(adapter.parse('31/02/2026', null)!)).toBe(false);
  });

  it('muestra la fecha en formato peruano', () => {
    expect(adapter.format(new Date(2026, 10, 1), {})).toBe('1/11/2026');
  });
});
