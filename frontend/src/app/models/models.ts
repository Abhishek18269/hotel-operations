export type RoomStatus = 'READY' | 'OCCUPIED' | 'CLEANING' | 'OUT_OF_SERVICE';
export type BookingStatus = 'CONFIRMED' | 'CHECKED_IN' | 'CHECKED_OUT' | 'CANCELLED';
export type TaskStatus = 'PENDING' | 'IN_PROGRESS' | 'COMPLETED' | 'CANCELLED';
export interface RoomType { id: number; typeName: string; description?: string; baseRate: number; maxOccupancy: number; }
export interface Room { id: number; roomNumber: string; floor: number; roomTypeId: number; roomTypeName: string; roomStatus: RoomStatus; active: boolean; }
export interface Guest { id: number; guestCode: string; fullName: string; phone?: string; email?: string; address?: string; identityType: string; identityReference: string; }
export interface Reservation { id: number; reservationNumber: string; guestId: number; guestName: string; roomId: number; roomNumber: string; checkInDate: string; checkOutDate: string; guestCount: number; bookingStatus: BookingStatus; nightlyRate?: number; nights?: number; totalAmount: number; }
export interface HousekeepingTask { id: number; roomId: number; roomNumber: string; reservationId?: number; reservationNumber?: string; taskDate: string; taskType: string; assignedTo?: string; taskStatus: TaskStatus; remarks?: string; }
export interface Dashboard { rooms: number; readyRooms: number; occupiedRooms: number; cleaningRooms: number; activeReservations: number; pendingHousekeepingTasks: number; roomsRequiringCleaning: Room[]; }
export type EntityKind = 'room-types' | 'rooms' | 'guests';
