import { Request, Response } from 'express';
import * as crypto from 'crypto';
import bcrypt from 'bcryptjs';
import { otpDatabase } from './mfaController';

/**
 * Controller: Secure Password Reset Hashing Controller & Verification Engine
 */
export async function resetPassword(req: Request, res: Response): Promise<void> {
  try {
    const { userId, otpCode, newPassword, confirmPassword } = req.body;

    // 1. Inputs Check
    if (!userId || !otpCode || !newPassword || !confirmPassword) {
      res.status(400).json({
        success: false,
        error: 'MISSING_RESET_FIELDS',
        message: 'All fields (User ID, OTP Code, New Password, Confirm Password) are mandatory.'
      });
      return;
    }

    // 2. Identity Verification: Verify both password variables match identically
    if (newPassword !== confirmPassword) {
      res.status(400).json({
        success: false,
        error: 'PASSWORD_MISMATCH',
        message: 'The new password and confirmation password must match identically.'
      });
      return;
    }

    // 3. OTP Verification Session Retrieval
    const session = otpDatabase.get(userId);
    if (!session) {
      res.status(400).json({
        success: false,
        error: 'OTP_SESSION_NOT_FOUND',
        message: 'No active OTP verification request exists for this User ID.'
      });
      return;
    }

    // 4. Expiry Parameter Verification
    if (new Date() > session.expiresAt) {
      otpDatabase.delete(userId); // Immediately purge expired session
      res.status(400).json({
        success: false,
        error: 'OTP_EXPIRED',
        message: 'The OTP code has expired (validity is strictly 5 minutes). Please request a new one.'
      });
      return;
    }

    // 5. Error Attempt limit validation
    if (session.attemptsLeft <= 0) {
      otpDatabase.delete(userId); // Revoke session due to rate limit violation
      res.status(400).json({
        success: false,
        error: 'OTP_ATTEMPTS_EXHAUSTED',
        message: 'Maximum attempts reached. This verification token has been securely revoked.'
      });
      return;
    }

    // 6. Cryptographic evaluation of entered OTP
    const enteredCodeHash = crypto.createHash('sha256').update(otpCode).digest('hex');

    if (enteredCodeHash !== session.codeHash) {
      // Decrement attempts counter
      session.attemptsLeft -= 1;
      
      if (session.attemptsLeft <= 0) {
        otpDatabase.delete(userId);
        res.status(400).json({
          success: false,
          error: 'OTP_ATTEMPTS_EXHAUSTED',
          message: 'Maximum attempts reached. This verification token has been securely revoked.'
        });
        return;
      }

      res.status(400).json({
        success: false,
        error: 'INVALID_OTP_CODE',
        message: `The OTP verification code is invalid. You have ${session.attemptsLeft} attempts remaining before revocation.`,
        attemptsLeft: session.attemptsLeft
      });
      return;
    }

    // 7. Success: OTP code is correct!
    // Hash the password string using bcrypt with a secure work factor of 10
    const saltRounds = 10;
    const passwordHash = await bcrypt.hash(newPassword, saltRounds);

    // 8. Purge OTP session from state immediately to prevent reuse (One-Time token rule)
    otpDatabase.delete(userId);

    // 9. Persist update to mock/primary database collection profile
    console.log(`[DATABASE PERSISTENCE] Successfully updated password profile for user ${userId}. Password hash written: ${passwordHash}`);

    res.status(200).json({
      success: true,
      message: 'Password successfully changed and profile collection updated securely.',
      profileRef: userId,
      hashMetadata: {
        algorithm: 'bcrypt',
        workFactor: saltRounds,
        checksum: passwordHash.substring(0, 12) + '...'
      }
    });
  } catch (error: any) {
    console.error('[SECURITY_ERROR] Password Reset Hashing failure:', error.message);
    res.status(500).json({
      success: false,
      error: 'PASSWORD_RESET_ENGINE_FAILED',
      message: 'Failed to process password modifications.'
    });
  }
}
