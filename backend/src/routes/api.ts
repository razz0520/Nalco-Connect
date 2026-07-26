import { Router, Request, Response } from 'express';
import { validateLoginPayload } from '../middleware/authInterceptor';
import { geofenceGuard } from '../middleware/geofenceGuard';
import { requestMfaOtp } from '../controllers/mfaController';
import { resetPassword } from '../controllers/passwordResetController';

const router = Router();

/**
 * Endpoint: Secure Login Handler
 * Combines Payload Prefix Check, Captcha Check, and Geofence Guard verification pipeline.
 */
router.post('/auth/login', validateLoginPayload, geofenceGuard, (req: Request, res: Response) => {
  const { userId } = req.body;
  
  // Create secure session token representation
  const simulatedToken = `NCO_SECURE_JWT_${Buffer.from(JSON.stringify({ userId, issuedAt: Date.now() })).toString('base64').substring(0, 32)}`;

  res.status(200).json({
    success: true,
    message: 'Authorized successfully! Security policies (ID Prefix Format, Captcha validation, Geofence perimeter check) fully satisfied.',
    token: simulatedToken,
    userProfile: {
      userId,
      role: userId.startsWith('M') ? 'Manager' : userId.startsWith('E') ? 'Employee' : 'Supplier'
    }
  });
});

/**
 * Endpoint: Multi-Factor Authentication (MFA) OTP generation
 */
router.post('/auth/request-otp', requestMfaOtp);

/**
 * Endpoint: Password modification reset controller
 */
router.post('/auth/reset-password', resetPassword);

export default router;
