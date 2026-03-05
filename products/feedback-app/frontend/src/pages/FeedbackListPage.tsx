import { useNavigate } from 'react-router';
import { useQuery } from '@tanstack/react-query';
import Button from '@mui/material/Button';
import Table from '@mui/material/Table';
import TableBody from '@mui/material/TableBody';
import TableCell from '@mui/material/TableCell';
import TableContainer from '@mui/material/TableContainer';
import TableHead from '@mui/material/TableHead';
import TableRow from '@mui/material/TableRow';
import Paper from '@mui/material/Paper';
import Chip from '@mui/material/Chip';
import Typography from '@mui/material/Typography';
import Box from '@mui/material/Box';
import CircularProgress from '@mui/material/CircularProgress';
import Alert from '@mui/material/Alert';
import { listFeedback } from '../api/feedback';
import type { FeedbackStatus } from '../types';

const statusColor: Record<FeedbackStatus, 'default' | 'primary' | 'success' | 'secondary'> = {
  OPEN: 'primary',
  IN_PROGRESS: 'default',
  RESOLVED: 'success',
  CLOSED: 'secondary',
};

export default function FeedbackListPage() {
  const navigate = useNavigate();
  const { data: items, isLoading, error } = useQuery({
    queryKey: ['feedback'],
    queryFn: listFeedback,
  });

  if (isLoading) return <CircularProgress sx={{ display: 'block', mx: 'auto', mt: 8 }} />;
  if (error) return <Alert severity="error">{(error as Error).message}</Alert>;

  return (
    <>
      <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', mb: 3 }}>
        <Typography variant="h5">Feedback</Typography>
        <Button variant="contained" onClick={() => navigate('/feedback/new')}>
          New Feedback
        </Button>
      </Box>
      {items && items.length > 0 ? (
        <TableContainer component={Paper}>
          <Table>
            <TableHead>
              <TableRow>
                <TableCell>Title</TableCell>
                <TableCell>Status</TableCell>
                <TableCell>Category</TableCell>
                <TableCell>Created</TableCell>
              </TableRow>
            </TableHead>
            <TableBody>
              {items.map((item) => (
                <TableRow key={item.id}>
                  <TableCell>{item.title}</TableCell>
                  <TableCell>
                    <Chip
                      label={item.status.replace('_', ' ')}
                      color={statusColor[item.status]}
                      size="small"
                    />
                  </TableCell>
                  <TableCell>{item.category || '—'}</TableCell>
                  <TableCell>{new Date(item.createdAt).toLocaleDateString()}</TableCell>
                </TableRow>
              ))}
            </TableBody>
          </Table>
        </TableContainer>
      ) : (
        <Paper sx={{ p: 4, textAlign: 'center' }}>
          <Typography color="text.secondary">No feedback items yet. Create one to get started.</Typography>
        </Paper>
      )}
    </>
  );
}
