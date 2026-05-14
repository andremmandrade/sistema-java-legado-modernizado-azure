import { API_BASE_URL } from '../api/http';
import { Alert, Paper, Stack, Typography } from '@mui/material';

export default function ConexaoPage() {
  return (
    <Stack spacing={2}>
      <Typography variant="h4">Conexao com Backend</Typography>
      <Paper variant="outlined" sx={{ p: 2.5, borderRadius: 3 }}>
        <Typography variant="body2" color="text.secondary">
          Base URL configurada
        </Typography>
        <Typography variant="body1" sx={{ mt: 1, fontFamily: 'monospace' }}>
          {API_BASE_URL}
        </Typography>
      </Paper>
      <Alert severity="info">
        Configure VITE_API_BASE_URL no arquivo .env para apontar para o gateway do APIM ou para o backend local.
      </Alert>
    </Stack>
  );
}
