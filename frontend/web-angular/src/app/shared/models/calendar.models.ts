export type AppointmentStatus = 'BOOKED' | 'RESCHEDULED' | 'COMPLETED' | 'CANCELLED' | 'NO_SHOW';
export type AppointmentMode = 'CABINET' | 'VIDEO';

export interface Appointment {
  id: string;
  doctorId: string;
  doctorName: string;
  specialty: string;
  patientId: string;
  patientName: string;
  start: string; // ISO
  durationMin: number;
  reason: string;
  mode: AppointmentMode;
  status: AppointmentStatus;
}
