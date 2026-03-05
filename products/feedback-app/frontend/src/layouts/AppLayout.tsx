import { Outlet } from 'react-router';
import AppBar from '@mui/material/AppBar';
import Toolbar from '@mui/material/Toolbar';
import Typography from '@mui/material/Typography';
import Button from '@mui/material/Button';
import Chip from '@mui/material/Chip';
import Container from '@mui/material/Container';
import Box from '@mui/material/Box';
import { useAuth } from '../auth/AuthContext';

export default function AppLayout() {
  const { tenantId, logout } = useAuth();

  const truncatedTenant = tenantId
    ? tenantId.length > 12 ? `${tenantId.slice(0, 12)}...` : tenantId
    : '';

  return (
    <Box sx={{ display: 'flex', flexDirection: 'column', minHeight: '100vh' }}>
      <AppBar position="static">
        <Toolbar>
          <Typography variant="h6" sx={{ flexGrow: 1 }}>
            Feedback App
          </Typography>
          {truncatedTenant && (
            <Chip
              label={`Tenant: ${truncatedTenant}`}
              size="small"
              sx={{ mr: 2, color: 'white', borderColor: 'rgba(255,255,255,0.5)' }}
              variant="outlined"
            />
          )}
          <Button color="inherit" onClick={logout}>
            Logout
          </Button>
        </Toolbar>
      </AppBar>
      <Container maxWidth="md" sx={{ mt: 4, mb: 4, flex: 1 }}>
        <Outlet />
      </Container>
    </Box>
  );
}
