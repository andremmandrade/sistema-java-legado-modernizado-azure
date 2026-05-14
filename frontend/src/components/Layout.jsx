import { useMemo, useState } from 'react';
import { Link, useLocation, useNavigate } from 'react-router-dom';
import {
  AppBar,
  Box,
  Drawer,
  IconButton,
  List,
  ListItemButton,
  ListItemIcon,
  ListItemText,
  Toolbar,
  Typography,
  Chip
} from '@mui/material';
import DashboardRoundedIcon from '@mui/icons-material/DashboardRounded';
import GroupsRoundedIcon from '@mui/icons-material/GroupsRounded';
import BusinessRoundedIcon from '@mui/icons-material/BusinessRounded';
import BadgeRoundedIcon from '@mui/icons-material/BadgeRounded';
import Inventory2RoundedIcon from '@mui/icons-material/Inventory2Rounded';
import HubRoundedIcon from '@mui/icons-material/HubRounded';
import MenuRoundedIcon from '@mui/icons-material/MenuRounded';

const drawerWidth = 286;

const items = [
  { to: '/', label: 'Visao Geral', icon: <DashboardRoundedIcon /> },
  { to: '/clientes', label: 'Clientes', icon: <GroupsRoundedIcon /> },
  { to: '/fornecedores', label: 'Fornecedores', icon: <BusinessRoundedIcon /> },
  { to: '/funcionarios', label: 'Funcionarios', icon: <BadgeRoundedIcon /> },
  { to: '/produtos', label: 'Produtos', icon: <Inventory2RoundedIcon /> },
  { to: '/conexao', label: 'Conexao', icon: <HubRoundedIcon /> }
];

export default function Layout({ children }) {
  const navigate = useNavigate();
  const location = useLocation();
  const [mobileOpen, setMobileOpen] = useState(false);

  const pageTitle = useMemo(() => {
    const current = items.find((item) => item.to === location.pathname);
    return current ? current.label : 'Sistema Java UI';
  }, [location.pathname]);

  const drawerContent = (
    <Box sx={{ height: '100%', bgcolor: '#0f172a', color: '#e2e8f0' }}>
      <Box sx={{ p: 2.5, borderBottom: '1px solid rgba(226,232,240,0.15)' }}>
        <Typography
          component={Link}
          to="/"
          sx={{ color: '#f8fafc', textDecoration: 'none', fontWeight: 700, fontSize: 20 }}
        >
          SISTEMA-JAVA UI
        </Typography>
        <Box sx={{ mt: 1 }}>
          <Chip label="Swing -> React" size="small" color="primary" />
        </Box>
      </Box>

      <List sx={{ px: 1.5, py: 2 }}>
        {items.map((item) => {
          const selected = location.pathname === item.to;
          return (
            <ListItemButton
              key={item.to}
              selected={selected}
              onClick={() => {
                navigate(item.to);
                setMobileOpen(false);
              }}
              sx={{
                mb: 0.6,
                borderRadius: 2,
                '&.Mui-selected': {
                  bgcolor: 'rgba(59,130,246,0.28)',
                  color: '#ffffff'
                },
                '&.Mui-selected:hover': {
                  bgcolor: 'rgba(59,130,246,0.36)'
                },
                '&:hover': {
                  bgcolor: 'rgba(148,163,184,0.18)'
                }
              }}
            >
              <ListItemIcon sx={{ color: 'inherit', minWidth: 40 }}>{item.icon}</ListItemIcon>
              <ListItemText primary={item.label} />
            </ListItemButton>
          );
        })}
      </List>
    </Box>
  );

  return (
    <Box sx={{ display: 'flex', minHeight: '100vh', bgcolor: 'background.default' }}>
      <AppBar
        position="fixed"
        elevation={0}
        sx={{
          width: { md: `calc(100% - ${drawerWidth}px)` },
          ml: { md: `${drawerWidth}px` },
          bgcolor: 'background.paper',
          color: 'text.primary',
          borderBottom: '1px solid #e2e8f0'
        }}
      >
        <Toolbar>
          <IconButton
            edge="start"
            color="inherit"
            aria-label="menu"
            onClick={() => setMobileOpen((prev) => !prev)}
            sx={{ mr: 2, display: { md: 'none' } }}
          >
            <MenuRoundedIcon />
          </IconButton>
          <Typography variant="h6" noWrap component="div">
            {pageTitle}
          </Typography>
        </Toolbar>
      </AppBar>

      <Box component="nav" sx={{ width: { md: drawerWidth }, flexShrink: { md: 0 } }}>
        <Drawer
          variant="temporary"
          open={mobileOpen}
          onClose={() => setMobileOpen(false)}
          ModalProps={{ keepMounted: true }}
          sx={{
            display: { xs: 'block', md: 'none' },
            '& .MuiDrawer-paper': { width: drawerWidth, boxSizing: 'border-box' }
          }}
        >
          {drawerContent}
        </Drawer>

        <Drawer
          variant="permanent"
          sx={{
            display: { xs: 'none', md: 'block' },
            '& .MuiDrawer-paper': { width: drawerWidth, boxSizing: 'border-box', border: 'none' }
          }}
          open
        >
          {drawerContent}
        </Drawer>
      </Box>

      <Box
        component="main"
        sx={{
          flexGrow: 1,
          p: { xs: 2, sm: 3 },
          width: { md: `calc(100% - ${drawerWidth}px)` }
        }}
      >
        <Toolbar />
        {children}
      </Box>
    </Box>
  );
}
