import { Link } from 'react-router-dom';
import { Card, CardActionArea, CardContent, Stack, Typography } from '@mui/material';
import Grid from '@mui/material/Grid2';

const cards = [
  { title: 'Clientes', to: '/clientes', text: 'Consulta e cadastro em API dedicada.' },
  { title: 'Fornecedores', to: '/fornecedores', text: 'Migracao do modulo de parceiros.' },
  { title: 'Funcionarios', to: '/funcionarios', text: 'RH e operacao em fronteira desacoplada.' },
  { title: 'Produtos', to: '/produtos', text: 'Catalogo pronto para BFF e observabilidade.' }
];

export default function DashboardPage() {
  return (
    <Stack spacing={3}>
      <Stack
        spacing={1}
        sx={{
          p: { xs: 2, md: 3 },
          borderRadius: 3,
          bgcolor: 'background.paper',
          border: '1px solid #e2e8f0'
        }}
      >
        <Typography variant="h4">UI segregada do legado Swing</Typography>
        <Typography color="text.secondary" sx={{ maxWidth: 820 }}>
          Interface React desacoplada do monolito, com contratos HTTP para migracao incremental.
          O objetivo e manter continuidade operacional enquanto evoluimos a experiencia de uso.
        </Typography>
      </Stack>

      <Grid container spacing={2}>
        {cards.map((card) => (
          <Grid key={card.title} size={{ xs: 12, sm: 6, lg: 3 }}>
            <Card sx={{ height: '100%' }}>
              <CardActionArea component={Link} to={card.to} sx={{ height: '100%' }}>
                <CardContent>
                  <Typography variant="h6" gutterBottom>
                    {card.title}
                  </Typography>
                  <Typography variant="body2" color="text.secondary">
                    {card.text}
                  </Typography>
                </CardContent>
              </CardActionArea>
            </Card>
          </Grid>
        ))}
      </Grid>
    </Stack>
  );
}
