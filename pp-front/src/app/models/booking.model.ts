export interface Booking {
  id: number;
  customer: any;
  receiverName: string;
  receiverAddress: string;
  receiverPin: string;
  receiverContact: string;
  parcelDescription: string;
  weightInGrams: number;
  deliveryType: 'STANDARD' | 'EXPRESS' | 'SAME_DAY';
  packingPreference: 'BASIC' | 'PREMIUM';
  pickupTime?: string;
  dropoffTime?: string;
  serviceCost: number;
  status: BookingStatus;
  bookingDate: string;
  cancelledDate?: string;
}

export type BookingStatus = 'NEW' | 'SCHEDULED' | 'PICKED_UP' | 'ASSIGNED' | 'BOOKED' | 'IN_TRANSIT' | 'DELIVERED' | 'CANCELLED';

export interface BookingRequest {
  receiverName: string;
  receiverAddress: string;
  receiverPin: string;
  receiverContact: string;
  parcelDescription: string;
  weightInGrams: number;
  deliveryType: string;
  packingPreference: string;
  pickupTime?: string;
  dropoffTime?: string;
}