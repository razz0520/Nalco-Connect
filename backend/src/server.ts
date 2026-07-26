import express from 'express';
import cors from 'cors';
import helmet from 'helmet';
import * as dotenv from 'dotenv';
import apiRouter from './routes/api';

// Load environment variables from process env or defaults
dotenv.config();

const app = express();
const PORT = process.env.PORT || 3000;

// Apply production grade security headers
app.use(helmet());

// Configure standard cross-origin security rules
app.use(cors());

// Configure standard json request readers
app.use(express.json());
app.use(express.urlencoded({ extended: true }));

// Log request information beautifully
app.use((req, res, next) => {
  console.log(`[${new Date().toISOString()}] ${req.method} ${req.url} - IP: ${req.ip}`);
  next();
});

// Primary security routes collection
app.use('/api', apiRouter);

// Service healthcheck
app.get('/health', (req, res) => {
  res.status(200).json({
    status: 'ONLINE',
    systemTime: new Date().toISOString(),
    geofenceConfig: {
      active: true,
      facility: 'NALCO Angul Smelter Plant, Odisha'
    }
  });
});

app.listen(PORT, () => {
  console.log('===========================================================');
  console.log(`🔒 NALCO CONNECT SECURE BACKEND RUNNING ON PORT ${PORT}`);
  console.log(`🌐 Healthcheck endpoint: http://localhost:${PORT}/health`);
  console.log('===========================================================');
});
