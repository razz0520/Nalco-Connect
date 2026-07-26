import { Request, Response, NextFunction } from 'express';
import axios from 'axios';

/**
 * Middleware: Deterministic Mobile Payload Validation & Captcha Interceptor
 */
export async function validateLoginPayload(req: Request, res: Response, next: NextFunction): Promise<void> {
  try {
    const { userId, recaptchaToken } = req.body;

    // 1. Prefix Validation (E, S, M)
    if (!userId || typeof userId !== 'string') {
      res.status(400).json({
        success: false,
        error: 'INVALID_ID_FORMAT',
        message: 'User ID is required and must be a string.'
      });
      return;
    }

    const firstChar = userId.charAt(0);
    if (firstChar !== 'E' && firstChar !== 'S' && firstChar !== 'M') {
      res.status(400).json({
        success: false,
        error: 'INVALID_ID_PREFIX_FORMAT',
        message: 'User ID must start with an E (Employee), S (Staff/Supplier), or M (Manager) prefix.'
      });
      return;
    }

    // Strict format validation via regex
    // Employee: E-[0-9]{4,8}, Staff: S-[0-9]{4,8}, Manager: M-[0-9]{4,8}
    const idRegex = /^[ESM]-\d{4,8}$/;
    if (!idRegex.test(userId)) {
      res.status(400).json({
        success: false,
        error: 'INVALID_ID_PREFIX_FORMAT',
        message: 'User ID does not strictly comply with alphanumeric layout guidelines (e.g., E-123456).'
      });
      return;
    }

    // 2. Mobile Google reCAPTCHA v2 Validation
    if (!recaptchaToken) {
      res.status(400).json({
        success: false,
        error: 'CAPTCHA_MISSING',
        message: 'Google reCAPTCHA token is required for mobile authentication.'
      });
      return;
    }

    const secretKey = process.env.RECAPTCHA_SECRET_KEY || '6LeIxAcTAAAAAGG-vFI1TnFTxWfn-359DSpA6v9H'; // Default testing key
    
    // Post directly to Google reCAPTCHA verification endpoint
    const response = await axios.post(
      'https://www.google.com/recaptcha/api/siteverify',
      new URLSearchParams({
        secret: secretKey,
        response: recaptchaToken
      }).toString(),
      {
        headers: {
          'Content-Type': 'application/x-www-form-urlencoded'
        }
      }
    );

    const { success, score, 'error-codes': errorCodes } = response.data;

    if (!success) {
      res.status(400).json({
        success: false,
        error: 'CAPTCHA_VERIFICATION_FAILED',
        message: 'Google reCAPTCHA verification failed. Please try again.',
        details: errorCodes
      });
      return;
    }

    // Payload is fully verified. Proceed to credentials check.
    next();
  } catch (error: any) {
    console.error('[SECURITY_ERROR] Captcha/Payload verification interceptor failed:', error.message);
    res.status(500).json({
      success: false,
      error: 'SECURITY_INTERCEPTOR_FAILURE',
      message: 'Internal security engine error occurred.'
    });
  }
}
