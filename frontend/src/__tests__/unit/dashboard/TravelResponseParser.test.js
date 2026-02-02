import { describe, it, expect } from 'vitest';
import {
  parseBackendResponse,
  parseActivities,
  parseAccommodations,
  parseTransportation,
  groupActivitiesByCategory,
  sortHotelsByPrice
} from '../../../dashboard/itinerary/TravelResponseParser';

describe('TravelResponseParser - Unit Tests', () => {
  describe('parseBackendResponse', () => {
    it('should parse complete backend response correctly', () => {
      const mockData = {
        activity: {},
        accommodation: [],
        transportation: { entries: [] },
        status: 'success'
      };

      const result = parseBackendResponse(mockData);

      expect(result).toBeDefined();
      expect(result).toHaveProperty('activities');
      expect(result).toHaveProperty('accommodations');
      expect(result).toHaveProperty('transportation');
      expect(result).toHaveProperty('status');
      expect(result.status).toBe('success');
    });

    it('should return null when data is null', () => {
      const result = parseBackendResponse(null);
      expect(result).toBeNull();
    });

    it('should return null when data is undefined', () => {
      const result = parseBackendResponse(undefined);
      expect(result).toBeNull();
    });

    it('should return null when results property is missing', () => {
      const result = parseBackendResponse({});
      expect(result).toBeDefined();
      expect(result.activities).toEqual([]);
      expect(result.accommodations).toEqual([]);
      expect(result.transportation).toEqual({});
    });

    it('should handle partial data with missing collectors', () => {
      const mockData = {
        activity: null,
        accommodation: null,
        transportation: null,
        status: 'partial'
      };

      const result = parseBackendResponse(mockData);

      expect(result).toBeDefined();
      expect(result.activities).toEqual([]);
      expect(result.accommodations).toEqual([]);
      expect(result.transportation).toEqual({});
      expect(result.status).toBe('partial');
    });
  });

  describe('parseActivities', () => {
    it('should parse activities correctly from valid data', () => {
      const mockActivitiesData = {
        museums: {
          attractions: [
            {
              name: 'Louvre Museum',
              description: 'Famous art museum',
              location: 'Paris, France',
              priceInfo: '€17',
              hours: '9 AM - 6 PM',
              url: 'https://louvre.fr',
              rating: 4.8
            },
            {
              name: 'British Museum',
              description: 'History museum',
              location: 'London, UK',
              priceInfo: 'Free',
              hours: '10 AM - 5 PM',
              url: 'https://britishmuseum.org',
              rating: 4.7
            }
          ]
        }
      };

      const result = parseActivities(mockActivitiesData);

      expect(result).toHaveLength(2);
      expect(result[0]).toMatchObject({
        category: 'museums',
        name: 'Louvre Museum',
        description: 'Famous art museum',
        location: 'Paris, France',
        priceInfo: '€17',
        hours: '9 AM - 6 PM',
        url: 'https://louvre.fr',
        rating: 4.8
      });
      expect(result[0].id).toBe('museums-Louvre Museum');
    });

    it('should handle multiple providers with different categories', () => {
      const mockActivitiesData = {
        museums: {
          attractions: [
            {
              name: 'Museum A',
              description: 'First museum',
              location: 'Location A',
              priceInfo: '$10',
              hours: '9-5',
              url: 'http://a.com',
              rating: 4.5
            }
          ]
        },
        parks: {
          attractions: [
            {
              name: 'Park B',
              description: 'Nice park',
              location: 'Location B',
              priceInfo: 'Free',
              hours: '24/7',
              url: 'http://b.com',
              rating: 4.3
            }
          ]
        }
      };

      const result = parseActivities(mockActivitiesData);

      expect(result).toHaveLength(2);
      expect(result[0].category).toBe('museums');
      expect(result[1].category).toBe('parks');
    });

    it('should return empty array when activitiesCollector is null', () => {
      const result = parseActivities(null);
      expect(result).toEqual([]);
    });

    it('should return empty array when activitiesCollector is undefined', () => {
      const result = parseActivities(undefined);
      expect(result).toEqual([]);
    });

    it('should return empty array when providerResults is missing', () => {
      const result = parseActivities({});
      expect(result).toEqual([]);
    });

    it('should handle empty providerResults array', () => {
      const mockActivitiesData = {};

      const result = parseActivities(mockActivitiesData);
      expect(result).toEqual([]);
    });

    it('should skip providers with no attractions', () => {
      const mockActivitiesData = {
        museums: {}
      };

      const result = parseActivities(mockActivitiesData);
      expect(result).toEqual([]);
    });

    it('should handle missing activity_provider_results', () => {
      const mockActivitiesData = {
        museums: {
          attractions: null
        }
      };

      const result = parseActivities(mockActivitiesData);
      expect(result).toEqual([]);
    });
  });

  describe('parseAccommodations', () => {
    it('should parse accommodations correctly from valid data', () => {
      const mockAccommodationData = [
        {
          entries: [
            {
              key: 'hotel',
              value: "hotels=[CleanedHotel{name='Grand Hotel', url='https://grandhotel.com', ratePerNight='$250', totalRate='$1000', rating='4.5', checkInTime='3 PM', checkOutTime='11 AM', gpsCoordinates=(48.8566, 2.3522)}, CleanedHotel{name='Budget Inn', url='https://budgetinn.com', ratePerNight='$80', totalRate='$320', rating='3.8', checkInTime='2 PM', checkOutTime='10 AM', gpsCoordinates=(48.8570, 2.3530)}])"
            }
          ]
        }
      ];

      const result = parseAccommodations(mockAccommodationData);

      expect(result).toHaveLength(2);
      expect(result[0]).toMatchObject({
        name: 'Grand Hotel',
        url: 'https://grandhotel.com',
        ratePerNight: '$250',
        totalRate: '$1000',
        rating: '4.5',
        checkInTime: '3 PM',
        checkOutTime: '11 AM'
      });
      expect(result[0].coordinates).toEqual({ lat: 48.8566, lng: 2.3522 });
    });

    it('should return empty array when accommodationCollector is null', () => {
      const result = parseAccommodations(null);
      expect(result).toEqual([]);
    });

    it('should return empty array when accommodationCollector is undefined', () => {
      const result = parseAccommodations(undefined);
      expect(result).toEqual([]);
    });

    it('should return empty array when results property is missing', () => {
      const result = parseAccommodations({});
      expect(result).toEqual([]);
    });

    it('should handle empty results array', () => {
      const mockAccommodationData = [];

      const result = parseAccommodations(mockAccommodationData);
      expect(result).toEqual([]);
    });

    it('should skip results with no hotels', () => {
      const mockAccommodationData = [
        {
          entries: [
            {
              key: 'hotel',
              value: "hotels=[])"
            }
          ]
        }
      ];

      const result = parseAccommodations(mockAccommodationData);
      expect(result).toEqual([]);
    });

    it('should handle missing nested preferences', () => {
      const mockAccommodationData = [
        {
          entries: []
        }
      ];

      const result = parseAccommodations(mockAccommodationData);
      expect(result).toEqual([]);
    });
  });

  describe('parseTransportation', () => {
    it('should parse transportation correctly from valid data', () => {
      const mockTransportationData = {
        entries: [
          {
            key: 'driving',
            value: "DirectionsAgentResponse(message=Route found, directions=GoogleDirectionsResponse(status=OK, error=null, routes=[Route 1]))"
          },
          {
            key: 'transit',
            value: "DirectionsAgentResponse(message=Transit route found, directions=GoogleDirectionsResponse(status=OK, error=null, routes=[Route 2]))"
          }
        ]
      };

      const result = parseTransportation(mockTransportationData);

      expect(Object.keys(result)).toHaveLength(2);
      expect(result).toHaveProperty('driving');
      expect(result).toHaveProperty('transit');
      expect(result.driving.message).toBe('Route found');
      expect(result.driving.status).toBe('OK');
      expect(result.driving.routes).toHaveLength(1);
      expect(result.transit.message).toBe('Transit route found');
    });

    it('should clean mode names correctly', () => {
      const mockTransportationData = {
        entries: [
          {
            key: 'walking',
            value: "DirectionsAgentResponse(message=Walking route, directions=GoogleDirectionsResponse(status=OK, error=null, routes=[]))"
          }
        ]
      };

      const result = parseTransportation(mockTransportationData);

      expect(result).toHaveProperty('walking');
      expect(result.walking).toBeDefined();
    });

    it('should return empty object when transportationCollector is null', () => {
      const result = parseTransportation(null);
      expect(result).toEqual({});
    });

    it('should return empty object when transportationCollector is undefined', () => {
      const result = parseTransportation(undefined);
      expect(result).toEqual({});
    });

    it('should return empty object when results property is missing', () => {
      const result = parseTransportation({});
      expect(result).toEqual({});
    });

    it('should handle empty results array', () => {
      const mockTransportationData = {
        entries: []
      };

      const result = parseTransportation(mockTransportationData);
      expect(result).toEqual({});
    });

    it('should handle missing routes with empty array', () => {
      const mockTransportationData = {
        entries: [
          {
            key: 'driving',
            value: "DirectionsAgentResponse(message=No routes, directions=GoogleDirectionsResponse(status=ZERO_RESULTS, error=null, routes=[]))"
          }
        ]
      };

      const result = parseTransportation(mockTransportationData);

      expect(result.driving.routes).toEqual([]);
    });

    it('should skip modes with missing data', () => {
      const mockTransportationData = {
        entries: [
          {
            key: 'driving',
            value: '[]'
          }
        ]
      };

      const result = parseTransportation(mockTransportationData);
      expect(result).toEqual({});
    });
  });

  describe('groupActivitiesByCategory', () => {
    it('should group activities by category correctly', () => {
      const activities = [
        { category: 'museums', name: 'Museum A' },
        { category: 'parks', name: 'Park A' },
        { category: 'museums', name: 'Museum B' },
        { category: 'parks', name: 'Park B' },
        { category: 'restaurants', name: 'Restaurant A' }
      ];

      const result = groupActivitiesByCategory(activities);

      expect(Object.keys(result)).toHaveLength(3);
      expect(result.museums).toHaveLength(2);
      expect(result.parks).toHaveLength(2);
      expect(result.restaurants).toHaveLength(1);
      expect(result.museums[0].name).toBe('Museum A');
      expect(result.museums[1].name).toBe('Museum B');
    });

    it('should handle empty activities array', () => {
      const result = groupActivitiesByCategory([]);
      expect(result).toEqual({});
    });

    it('should handle single activity', () => {
      const activities = [
        { category: 'museums', name: 'Museum A' }
      ];

      const result = groupActivitiesByCategory(activities);

      expect(Object.keys(result)).toHaveLength(1);
      expect(result.museums).toHaveLength(1);
    });

    it('should handle activities with same category', () => {
      const activities = [
        { category: 'museums', name: 'Museum A' },
        { category: 'museums', name: 'Museum B' },
        { category: 'museums', name: 'Museum C' }
      ];

      const result = groupActivitiesByCategory(activities);

      expect(Object.keys(result)).toHaveLength(1);
      expect(result.museums).toHaveLength(3);
    });
  });

  describe('sortHotelsByPrice', () => {
    it('should sort hotels by price ascending by default', () => {
      const hotels = [
        { name: 'Hotel A', ratePerNight: '$300' },
        { name: 'Hotel B', ratePerNight: '$150' },
        { name: 'Hotel C', ratePerNight: '$250' }
      ];

      const result = sortHotelsByPrice(hotels);

      expect(result[0].name).toBe('Hotel B');
      expect(result[1].name).toBe('Hotel C');
      expect(result[2].name).toBe('Hotel A');
    });

    it('should sort hotels by price descending when specified', () => {
      const hotels = [
        { name: 'Hotel A', ratePerNight: '$300' },
        { name: 'Hotel B', ratePerNight: '$150' },
        { name: 'Hotel C', ratePerNight: '$250' }
      ];

      const result = sortHotelsByPrice(hotels, false);

      expect(result[0].name).toBe('Hotel A');
      expect(result[1].name).toBe('Hotel C');
      expect(result[2].name).toBe('Hotel B');
    });

    it('should handle prices with different currency symbols', () => {
      const hotels = [
        { name: 'Hotel A', ratePerNight: '€300' },
        { name: 'Hotel B', ratePerNight: '£150' },
        { name: 'Hotel C', ratePerNight: '$250' }
      ];

      const result = sortHotelsByPrice(hotels);

      expect(result[0].ratePerNight).toBe('£150');
      expect(result[1].ratePerNight).toBe('$250');
      expect(result[2].ratePerNight).toBe('€300');
    });

    it('should handle prices with commas', () => {
      const hotels = [
        { name: 'Hotel A', ratePerNight: '$1,500' },
        { name: 'Hotel B', ratePerNight: '$500' },
        { name: 'Hotel C', ratePerNight: '$2,000' }
      ];

      const result = sortHotelsByPrice(hotels);

      expect(result[0].name).toBe('Hotel B');
      expect(result[1].name).toBe('Hotel A');
      expect(result[2].name).toBe('Hotel C');
    });

    it('should handle decimal prices', () => {
      const hotels = [
        { name: 'Hotel A', ratePerNight: '$150.99' },
        { name: 'Hotel B', ratePerNight: '$150.50' },
        { name: 'Hotel C', ratePerNight: '$151.00' }
      ];

      const result = sortHotelsByPrice(hotels);

      expect(result[0].name).toBe('Hotel B');
      expect(result[1].name).toBe('Hotel A');
      expect(result[2].name).toBe('Hotel C');
    });

    it('should not mutate original array', () => {
      const hotels = [
        { name: 'Hotel A', ratePerNight: '$300' },
        { name: 'Hotel B', ratePerNight: '$150' }
      ];

      const originalOrder = [...hotels];
      sortHotelsByPrice(hotels);

      expect(hotels[0].name).toBe(originalOrder[0].name);
      expect(hotels[1].name).toBe(originalOrder[1].name);
    });

    it('should handle empty array', () => {
      const result = sortHotelsByPrice([]);
      expect(result).toEqual([]);
    });

    it('should handle single hotel', () => {
      const hotels = [{ name: 'Hotel A', ratePerNight: '$150' }];
      const result = sortHotelsByPrice(hotels);

      expect(result).toHaveLength(1);
      expect(result[0].name).toBe('Hotel A');
    });
  });
});

