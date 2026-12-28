import { Fragment } from 'react';

import { rangeText, toHour } from './schedule.js';

// Vista de la semana. Es decorativa para lectores de pantalla: los datos están en "Horarios cargados"
export default function WeekGrid({ slots, week }) {
  const { days, firstHour, lastHour } = week;
  const hours = Array.from({ length: lastHour - firstHour }, (_, index) => firstHour + index);
  const row = (hour) => hour - firstHour + 2;
  return (
    <div className="week-scroll" aria-hidden="true">
      <div className="week" style={{
        gridTemplateColumns: `52px repeat(${days.length}, minmax(110px, 1fr))`,
        gridTemplateRows: `40px repeat(${hours.length}, 48px)`,
      }}>
        {days.map((day, index) => (
          <div key={day.value} className="week-day" style={{ gridColumn: index + 2, gridRow: 1 }}>{day.text}</div>
        ))}
        {hours.map((hour) => (
          <Fragment key={hour}>
            <div className="week-hour" style={{ gridColumn: 1, gridRow: row(hour) }}>{hour}:00</div>
            <div className="week-line" style={{ gridColumn: '2 / -1', gridRow: row(hour) }} />
          </Fragment>
        ))}
        {slots.map((slot) => (
          <div key={slot.id} className="week-slot" style={{
            gridColumn: days.findIndex((day) => day.value === slot.dayOfWeek) + 2,
            gridRow: `${row(toHour(slot.startTime))} / ${row(toHour(slot.endTime))}`,
          }}>
            {rangeText(slot)}
          </div>
        ))}
      </div>
    </div>
  );
}
