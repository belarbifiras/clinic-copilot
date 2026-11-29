export type Language = 'Français' | 'Arabe' | 'Anglais';

export interface Doctor {
  id: string;
  name: string;
  specialty: string;
  rating: number;
  reviewsCount: number;
  distanceKm: number;
  city: string;
  address: string;
  languages: Language[];
  verified: boolean;
  fee: number;
  bio: string;
  tone: 'primary' | 'info' | 'accent';
  online: boolean;
}

export type AppointmentStatus = 'confirme' | 'attente' | 'termine' | 'annule';

export interface Review {
  rating: number;
  comment: string;
  createdAt: string;
}

export interface PatientAppointment {
  id: string;
  doctorId: string;
  /** "YYYY-MM-DDTHH:mm" (heure locale) */
  start: string;
  durationMin: number;
  reason: string;
  status: AppointmentStatus;
  cancelReason?: string;
  review?: Review;
  createdAt?: string;
}

export const SLOT_TIMES = ['09:00', '09:30', '10:00', '10:30', '11:00', '11:30', '14:00', '14:30', '15:00', '15:30', '16:00', '16:30'];

export const CANCEL_REASONS = [
  'Je ne suis plus disponible',
  'Je me sens mieux',"J'ai trouvé un autre créneau",
  'Autre raison',
];

export const SPECIALTIES = ['Médecin généraliste', 'Pneumologue', 'Cardiologue', 'Pédiatre', 'Dermatologue', 'ORL'];
export const LANGUAGES: Language[] = ['Français', 'Arabe', 'Anglais'];