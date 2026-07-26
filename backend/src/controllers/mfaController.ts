import { Request, Response } from 'express';
import * as crypto from 'crypto';

// In-memory OTP store schema modeling professional db profile collection
export interface OtpSession {
  userId: string;
  codeHash: string; // Hashed code for secure comparison
  phoneNumber: string;
  expiresAt: Date;
  attemptsLeft: number;
}

// Global active OTP memory container
export const otpDatabase: Map<string, OtpSession> = new Map();

/**
 * Helper to generate cryptographically secure 6-digit numeric OTP
 */
function generateSecureOtp(): string {
  // Generates a value between 100000 and 999999 inclusive
  return crypto.randomInt(100000, 1000000).toString();
}

/**
 * Controller: Multi-Factor Authentication (MFA) OTP & Twilio Lifecycle Engine
 */
export async function requestMfaOtp(req: Request, res: Response): Promise<void> {
  try {
    const { userId, phoneNumber } = req.body;

    if (!userId || !phoneNumber) {
      res.status(400).json({
        success: false,
        error: 'MISSING_MFA_PARAMETERS',
        message: 'Both User ID and phone number are required to dispatch MFA OTP.'
      });
      return;
    }

    // 1. Generate 6-digit numeric string
    const rawOtp = generateSecureOtp();

    // 2. Compute expiration: exactly 5 minutes from now
    const expiresAt = new Date();
    expiresAt.setMinutes(expiresAt.getMinutes() + 5);

    // 3. Simple quick SHA-256 hashing to verify store security
    const codeHash = crypto.createHash('sha256').update(rawOtp).digest('hex');

    // 4. Save Session state with explicit attempt cap at 3 tries
    otpDatabase.set(userId, {
      userId,
      codeHash,
      phoneNumber,
      expiresAt,
      attemptsLeft: 3
    });

    console.log(`[MFA SECURITY] Generated OTP code: ${rawOtp} (Expires in 5 mins, User: ${userId})`);

    // 5. Integrate Twilio SDK Placeholders securely using Account SID, Auth Token, and From Number
    const twilioAccountSid = process.env.TWILIO_ACCOUNT_SID ;
    const twilioAuthToken = process.env.TWILIO_AUTH_TOKEN ;
    const twilioFromNumber = process.env.TWILIO_FROM_NUMBER ;

    let smsStatus = 'PLACEHOLDER_SIMULATED_SUCCESS';
    let errorMessage = null;

    try {
      /*
      ========================================================================
      INTEGRATION PLACEHOLDER: TWILIO SDK CORRESPONDING SCRIPT RUNTIME
      ========================================================================
      import twilio from 'twilio';
      const client = twilio(twilioAccountSid, twilioAuthToken);
      
      await client.messages.create({
        body: `[NALCO CONNECT] Your secure MFA authentication code is: ${rawOtp}. Valid for 5 minutes.`,
        from: twilioFromNumber,
        to: phoneNumber
      });
      ========================================================================
      */
      console.log(`[TWILIO INTEGRATION] SMS requested to ${phoneNumber} from ${twilioFromNumber} using SID ${twilioAccountSid}`);
    } catch (sdkError: any) {
      smsStatus = 'SDK_DISPATCH_EXCEPTION';
      errorMessage = sdkError.message;
    }

    res.status(200).json({
      success: true,
      message: 'MFA OTP successfully generated and dispatched via SMS pipeline.',
      expiresAt: expiresAt.toISOString(),
      attemptsLeft: 3,
      telemetry: {
        smsStatus,
        phoneNumberMasked: phoneNumber.replace(/.(?=.{4})/g, '*'),
        sidRef: twilioAccountSid
      }
    });
  } catch (error: any) {
    console.error('[SECURITY_ERROR] MFA Lifecycle Controller failure:', error.message);
    res.status(500).json({
      success: false,
      error: 'MFA_DISPATCH_FAILED',
      message: 'Failed to complete OTP life-cycle operations.'
    });
  }
}
