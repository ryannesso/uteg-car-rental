export interface AvailabilityResponse {
    carId: string;
    model: string;
    isAvailable: boolean;
    conflicts: number;
    estimatedPrice: number | null;
}

export interface ApiError {
    status: number;
    message: string;
}