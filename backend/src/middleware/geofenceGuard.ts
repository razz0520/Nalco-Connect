import { Request, Response, NextFunction } from 'express';
import * as fs from 'fs';
import * as path from 'path';

// NALCO Facility Coordinates (Angul Smelter, Odisha, India)
const NALCO_FACILITY_LAT = 20.8492;
const NALCO_FACILITY_LON = 85.1492;
const MAX_ALLOWED_DISTANCE_KM = 2.0; // 2 km perimeter check

/**
 * Calculates distance between two points on the Earth's surface using Haversine formula
 */
function calculateHaversineDistance(lat1: number, lon1: number, lat2: number, lon2: number): number {
  const R = 6371; // Radius of the earth in km
  const dLat = (lat2 - lat1) * (Math.PI / 180);
  const dLon = (lon2 - lon1) * (Math.PI / 180);
  const a =
    Math.sin(dLat / 2) * Math.sin(dLat / 2) +
    Math.cos(lat1 * (Math.PI / 180)) * Math.cos(lat2 * (Math.PI / 180)) *
    Math.sin(dLon / 2) * Math.sin(dLon / 2);
  const c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
  return R * c; // Distance in km
}

/**
 * Logs a geofence security violation alert entry to the /security_alerts filesystem collection
 */
function logSecurityViolation(userId: string, lat: number, lon: number, distance: number): void {
  const alertDir = path.join(__dirname, '../../../security_alerts');
  const alertFilePath = path.join(alertDir, 'violations.json');

  if (!fs.existsSync(alertDir)) {
    fs.mkdirSync(alertDir, { recursive: true });
  }

  const alertEntry = {
    timestamp: new Date().toISOString(),
    event: 'GEOFENCE_VIOLATION_BLOCKED',
    userId,
    deviceCoordinates: { latitude: lat, longitude: lon },
    facilityCoordinates: { latitude: NALCO_FACILITY_LAT, longitude: NALCO_FACILITY_LON },
    distanceKm: parseFloat(distance.toFixed(3)),
    limitKm: MAX_ALLOWED_DISTANCE_KM,
    action: 'FORBIDDEN_403_BLOCKED'
  };

  fs.appendFileSync(alertFilePath, JSON.stringify(alertEntry) + '\n', 'utf8');
  console.warn(`[SECURITY ALERT] Geofence violation recorded for user ${userId}. Distance: ${distance.toFixed(3)} km.`);
}

/**
 * Middleware: Mobile Native Geofence Guard
 */
export function geofenceGuard(req: Request, res: Response, next: NextFunction): void {
  const { userId, latitude, longitude } = req.body;

  // Validate geofence inputs
  if (latitude === undefined || longitude === undefined) {
    res.status(400).json({
      success: false,
      error: 'COORDINATES_MISSING',
      message: 'Mobile GPS coordinates (latitude, longitude) are mandatory for verification.'
    });
    return;
  }

  const latNum = parseFloat(latitude);
  const lonNum = parseFloat(longitude);

  if (isNaN(latNum) || isNaN(lonNum)) {
    res.status(400).json({
      success: false,
      error: 'INVALID_COORDINATES',
      message: 'Mobile GPS coordinates must be valid float values.'
    });
    return;
  }

  // Calculate distance using the Haversine formula
  const distance = calculateHaversineDistance(latNum, lonNum, NALCO_FACILITY_LAT, NALCO_FACILITY_LON);

  if (distance > MAX_ALLOWED_DISTANCE_KM) {
    // Geofence perimeter violated!
    logSecurityViolation(userId || 'ANONYMOUS', latNum, lonNum, distance);

    res.status(403).json({
      success: false,
      error: 'GEOFENCE_VIOLATION',
      message: 'Access Denied: You are outside the authorized NALCO secure operational facility perimeter.',
      perimeterDetails: {
        distanceKm: parseFloat(distance.toFixed(3)),
        limitKm: MAX_ALLOWED_DISTANCE_KM
      }
    });
    return;
  }

  // Coordinates are valid and within secure geofence boundaries. Proceed!
  next();
}
